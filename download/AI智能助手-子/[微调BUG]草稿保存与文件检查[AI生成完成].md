# [微调BUG]草稿保存与文件检查[AI生成完成]

## BUG来源

BUG ID: 322757893727670272

## BUG要求（4项）

1. 编辑完善环节实现保存已生成的文档草稿，实现跳转至文件检查界面进行检查
2. 保存成功的文件在编辑完善环节的后以环节展示，选择不同的项目展示已保存的草稿，并且也可以返回上一步继续编辑
3. 在文件检查界面可以选择不同项目下的已生成的投标文件草稿，进行检查
4. 文件检查需要调用大模型，不要用模拟数据

## 现状分析

| # | 要求 | 现状 | 差距 |
|---|------|------|------|
| 1 | 编辑完善保存草稿+跳转检查 | `handleSaveDraft`已存在但未设状态为draft；`goCheckPage`已存在 | ⚠️保存需同步状态 |
| 2 | 草稿列表展示+按项目选择+返回上一步 | step3无草稿列表、无项目选择、无返回按钮 | ❌前端需补 |
| 3 | 检查页选择不同项目草稿 | `loadFileOptions`仅加载`completed`状态任务，不含`draft` | ❌前端需补 |
| 4 | 检查调用大模型 | `executeCheck`→`aiExternalClient.checkBidDocument()`已调用真实AI | ✅已满足 |

## 修改方案

### 一、前端修改

#### 1. generate/index.vue — handleSaveDraft增加draft状态

**文件**: `ai-assistant/generate/index.vue`

- `handleSaveDraft`方法增加`generateStatus: 'draft'`字段，确保保存时后端状态正确
- 保存后自动调用`loadDraftList()`刷新草稿列表

#### 2. generate/index.vue — 编辑完善环节增加草稿列表

**文件**: `ai-assistant/generate/index.vue`

- step3顶部增加"已保存草稿"区域：调用`listGenerateTasks`获取`draft`+`completed`状态任务
- 增加`draftProjectFilter`下拉框，按项目筛选草稿
- 增加`draftProjectOptions`和`filteredDrafts`计算属性
- 点击草稿加载其`generatedContent`到编辑区（复用`applyGeneratedContent`）
- step3外层包裹`edit-step-wrapper`容器
- `goStep`进入step3时自动调用`loadDraftList()`

#### 3. GenerateContentPane.vue — 底部栏增加返回按钮

**文件**: `ai-assistant/components/GenerateContentPane.vue`

- `bottom-bar`增加"返回上一步"按钮，emit `go-back` 事件

#### 4. check/index.vue — 检查页包含草稿

**文件**: `ai-assistant/check/index.vue`

- `loadFileOptions`中`listGenerateTasks`过滤条件从`t.generateStatus === 'completed'`改为`t.generateStatus === 'completed' || t.generateStatus === 'draft'`

### 二、后端修改

无需修改。现有API已满足：
- `GET /ai-assistant/generate/list` 不传`generateStatus`返回全部任务
- `GET /ai-assistant/generate/{id}` 返回含`generatedContent`的详情
- `PUT /ai-assistant/generate` 可更新`generatedContent`+`generateStatus`
- `POST /ai-assistant/check/{id}/execute` 已调用真实AI大模型

### 三、数据库修改

无需修改。`bid_generate_task.generate_status`已有`draft`值支持。

## 数据流

```
保存草稿: 编辑区sectionContents → updateGenerateTask(id, {generatedContent, generateStatus:'draft'}) → 后端更新
加载草稿: listGenerateTasks → 按projectId分组展示 → 点击 → getGenerateDetail → applyGeneratedContent
跳转检查: goCheckPage → router.push('/ai-assistant/check?generateTaskId=xxx')
检查页加载: listGenerateTasks(含draft) + listCheckReports → 合并为fileOptions下拉列表
执行检查: startCheck创建报告 → executeCheck(reportId, {parseResultId, generateTaskId}) → aiExternalClient.checkBidDocument → 写入BidCheckReport
```

## 修改文件清单

| 文件 | 修改内容 |
|------|----------|
| `src/front/src/views/ai-assistant/generate/index.vue` | handleSaveDraft增加draft状态；step3增加草稿列表+项目筛选+返回按钮；新增loadDraftList/handleLoadDraft/goCheckPage方法；新增draftList/draftProjectFilter数据；新增draftProjectOptions/filteredDrafts计算属性 |
| `src/front/src/views/ai-assistant/components/GenerateContentPane.vue` | 底部栏增加"返回上一步"按钮 |
| `src/front/src/views/ai-assistant/check/index.vue` | loadFileOptions过滤条件增加draft状态 |

## 测试覆盖

- 界面测试用例6条，覆盖全部4项BUG要求
- 包含页面操作+数据库交互验证
