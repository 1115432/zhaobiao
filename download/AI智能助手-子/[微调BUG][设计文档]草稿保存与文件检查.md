# [微调BUG][设计文档]草稿保存与文件检查

## BUG来源

BUG ID: 322936573313634304

## BUG要求（3项）

1. 投标草稿文件内容要支持保存信息
2. 在投标文件生成中编辑完善界面下方的提交智能检查，默认解析该文件内容
3. 文件智能检查上面的下拉框显示的就是文件生成草稿，供用户选择

## 现状分析

| # | 要求 | 现状 | 差距 |
|---|------|------|------|
| 1 | 草稿保存 | `handleSaveDraft`已通过`updateGenerateTask`将`sectionContents` JSON写入`generatedContent`字段；`loadDraftById`可回读 | ✅已满足 |
| 2 | 提交智能检查默认解析 | `goCheckPage`跳转check页并传`generateTaskId`，check页`created`能自动选中对应项，但**不自动触发检查** | ❌需自动触发检查 |
| 3 | 下拉框显示草稿 | `loadFileOptions`已加载draft+completed任务，标签为`(fileUrl \|\| '投标文件') + v(versionNo \|\| 1)（待检查）`，草稿无fileUrl时仅显示"投标文件 v1" | ⚠️标签需优化 |

## 修改方案

### 一、后端修改

#### 无需修改

后端接口已完备：
- `PUT /ai-assistant/generate` 支持更新`generatedContent`（草稿保存）
- `POST /ai-assistant/check` 创建检查报告
- `POST /ai-assistant/check/{id}/execute` 执行检查，已支持传入`parseResultId`和`generateTaskId`
- `GET /ai-assistant/generate/list` 返回生成任务列表（含projectId/parseResultId）

### 二、前端修改

#### 1. check页面自动触发检查（BUG要求2）

**文件**: `check/index.vue`  
**位置**: `created()` 生命周期

**现状逻辑**:
```
created → loadFileOptions → 匹配generateTaskId → 仅调用loadCheckResult
```
如果该任务尚无检查报告，`loadCheckResult`对`pending_`前缀项返回null，页面停在空状态。

**修改方案**:
在`created`回调中，匹配到generateTaskId后，判断选中项是否为`isPending`（待检查）：
- 如果是 → 自动调用`handleRecheck()`触发检查
- 如果不是 → 保持原逻辑`loadCheckResult()`

**伪代码**:
```javascript
this.loadFileOptions().then(() => {
  const qTaskId = this.$route.query.generateTaskId
  if (qTaskId) {
    const match = this.fileOptions.find(f => String(f.generateTaskId) === String(qTaskId))
    if (match) {
      this.selectedFile = match.id
      // 新增：如果是待检查项，自动触发检查
      if (match.isPending) {
        this.$nextTick(() => this.handleRecheck())
      } else {
        this.loadCheckResult()
      }
      return
    }
  }
  if (this.selectedFile) this.loadCheckResult()
})
```

#### 2. 下拉框标签优化（BUG要求3）

**文件**: `check/index.vue`  
**位置**: `loadFileOptions()` 方法中pendingItems的label生成

**现状**: `label: (t.fileUrl || '投标文件') + ' v' + (t.versionNo || 1) + '（待检查）'`

**修改**: 使用docType翻译为中文 + "草稿"标识：
```javascript
const docTypeMap = { technical: '技术标', business: '商务标', qualification: '资格标' }
label: (docTypeMap[t.docType] || '投标文件') + '草稿 v' + (t.versionNo || 1) + '（待检查）'
```

### 三、数据库修改

无需修改。`bid_generate_task`和`bid_check_report`表结构已满足需求。

## 数据流

```
保存草稿:
  前端sectionContents → JSON.stringify → PUT /generate → bid_generate_task.generated_content

提交智能检查（从生成页跳转）:
  goCheckPage → /check?generateTaskId=xxx
  → check页created匹配generateTaskId
  → 自动handleRecheck → POST /check(创建报告) → POST /check/{id}/execute(执行AI检查)
  → 加载检查结果展示

下拉框加载:
  loadFileOptions → GET /generate/list(取draft+completed) → 生成标签 → 合并到fileOptions
```
