# [TASK-004] AI智能助手-子[前后端对接任务][接口联调][AI生成完成]

## 一、任务概述

将 AI 智能助手三页（parse / generate / check）及关联组件从 Mock 驱动切换为真实后端 API，完成解析→生成→检查闭环联调。

**需求范围**：AI智能助手-子（321585411045937152）  
**关联路由**：`/ai-assistant/parse`、`/ai-assistant/generate`、`/ai-assistant/check`

---

## 二、Demo 参考分析

### 2.1 检索过程

| 次序 | keywords | 结果 |
|------|----------|------|
| 1 | （空，size=50） | 14 条系统/个人 Demo |
| 2 | Vue API axios frontend backend | 无命中 |
| 3 | RAG knowledge mount project | RAG知识库demo（315771274277638144） |
| 4 | bid parse generate check assistant | 无命中 |

### 2.2 选用 Demo：RAG知识库Demo（315771274277638144）

**解压目录**：`E:\Code\bid_cost\download\demo-rag\RAG知识库Demo\RAG知识库Demo\`（TASK-002 已解压，本次复用）

**包含文件（43 个）**：

| 目录 | 核心文件 | 逻辑说明 |
|------|----------|----------|
| backend/service | RagKbServiceImpl.java | RAG 知识库 CRUD + MCP 向量检索 |
| backend/service | ProjectKbMountServiceImpl.java | 项目知识库挂载关系管理 |
| frontend/api | projectKbMountApi.js | 挂载列表 API 封装（`/project/kb-mount/list`） |
| frontend/api | ragKbApi.js | 知识库管理 API |

### 2.3 与当前任务关联性

- **projectKbMountApi.js**：KbMountBar 挂载条 API 封装模式参考，已对接 `/project/kb-mount/list`（后端未实现时降级 localStorage）
- **RagKbServiceImpl**：解析编排 RAG 检索流程参考
- **前端 API 分层**：request 封装 + 页面调用模式与本次 `api/ai-assistant/index.js` 一致

---

## 三、开发步骤

### 步骤 1：扩展 API 层

- `src/front/src/api/ai-assistant/index.js` 新增 8 个编排接口 + `listProjectKbMounts`
- 修正 `updateCheckStatus` 路径为 `PUT /check/{id}/status`

### 步骤 2：新增字段映射工具

- `src/front/src/utils/ai-assistant-mapper.js`：parseStatus/checkDetail/模板/生成内容统一映射

### 步骤 3：解析页对接

- `parse/index.vue`：Mock → `listParseFiles` / `getParseResult` / `startParse` / `executeParse` / `submitBidDecision`
- 上传流程：POST 创建记录 → execute 触发编排
- 参标决策：PUT decision 接口，放弃时弹窗收集 reason

### 步骤 4：生成页对接

- `generate/index.vue`：已解析项目列表 → `recommendTemplate` → `startGenerate` + `executeGenerate`
- 编辑区：`generatedContent` JSON 映射章节
- 偏离表导出：`exportDeviation` blob 下载

### 步骤 5：检查页对接

- `check/index.vue`：`listCheckReports` / `getCheckResult` / `executeCheck` / `exportCheckReport` / `submitCheckApproval`
- `checkDetail` 字段映射六维评分与问题列表
- 无报告时从已完成 generate 任务创建检查记录

### 步骤 6：组件改造

- `KbMountBar.vue`：API 优先 + localStorage 降级
- `ParseDetailTabs.vue`：风险 Tab 调 `listRisks` 后端列表
- `GenerateAiPanel.vue`：新增偏离表导出按钮

### 步骤 7：编译验证

```bash
cd src/front
npm run build:prod
```

**结果**：编译成功（exit 0），3 条 CSS 顺序警告（非阻断）

---

## 四、变更文件清单

| 文件 | 类型 | 说明 |
|------|------|------|
| src/front/src/api/ai-assistant/index.js | 修改 | +8 编排 API + 挂载 API，修正 check status |
| src/front/src/utils/ai-assistant-mapper.js | 新增 | 前后端字段映射工具 |
| src/front/src/utils/request.js | 修改 | 雪花 ID 字段补 generateTaskId/flowId |
| src/front/src/views/ai-assistant/parse/index.vue | 修改 | Mock→真实 API |
| src/front/src/views/ai-assistant/generate/index.vue | 修改 | Mock→真实 API |
| src/front/src/views/ai-assistant/check/index.vue | 修改 | Mock→真实 API |
| src/front/src/views/ai-assistant/components/KbMountBar.vue | 修改 | 挂载 API + 降级 |
| src/front/src/views/ai-assistant/components/ParseDetailTabs.vue | 修改 | 风险列表 API |
| src/front/src/views/ai-assistant/components/GenerateAiPanel.vue | 修改 | 偏离表导出 |

**保留 Mock（按任务要求）**：

| 文件 | 说明 |
|------|------|
| mock/ai-assistant-chat.js | AiChatPanel 对话面板暂保留 Mock |
| mock/ai-assistant-parse.js | 未被页面引用，可后续清理 |
| mock/ai-assistant-check.js | 未被页面引用，可后续清理 |

---

## 五、接口对齐核查

### 5.1 已对接接口（URL / 方法 / 字段）

| 前端函数 | 后端路径 | 对齐状态 |
|----------|----------|----------|
| listParseFiles | GET /ai-assistant/parse/list | ✅ projectId 驼峰 |
| getParseResult | GET /ai-assistant/parse/{id} | ✅ |
| startParse | POST /ai-assistant/parse | ✅ 返回 data=id |
| executeParse | POST /ai-assistant/parse/{id}/execute | ✅ |
| submitBidDecision | PUT /ai-assistant/parse/{id}/decision | ✅ decision/reason |
| recommendTemplate | GET /ai-assistant/generate/recommend?parseResultId= | ✅ |
| startGenerate | POST /ai-assistant/generate | ✅ |
| executeGenerate | POST /ai-assistant/generate/{id}/execute | ✅ templateId/parseResultId |
| exportDeviation | GET /ai-assistant/generate/{id}/deviation/export | ✅ blob |
| listCheckReports | GET /ai-assistant/check/list | ✅ |
| getCheckResult | GET /ai-assistant/check/{id} | ✅ checkDetail 映射 |
| executeCheck | POST /ai-assistant/check/{id}/execute | ✅ |
| exportCheckReport | GET /ai-assistant/check/{id}/export | ✅ blob |
| submitCheckApproval | POST /ai-assistant/check/{id}/submit-approval | ✅ |
| listRisks | GET /ai-assistant/risk/list | ✅ ParseDetailTabs |

### 5.2 字段映射差异（已处理）

| 后端字段 | 前端展示字段 | 映射位置 |
|----------|-------------|----------|
| checkDetail | checkResult.dimensions/issues | ai-assistant-mapper.js |
| dimensions.code | dimensions.key | mapCheckDimensions |
| issues.severity | issues.sev | mapCheckIssues |
| riskLevel medium | level med | mapRiskRows |
| BidTemplate.templateName | tpl.name | mapTemplateList |

---

## 六、缺失 / 多余接口记录

### 6.1 前端需要但后端缺失

| 接口 | 说明 | 当前处理 |
|------|------|----------|
| GET /project/kb-mount/list | 项目知识库挂载列表 | KbMountBar 降级 localStorage |
| POST /ai-assistant/chat | AI 对话面板流式接口 | AiChatPanel 保留 Mock |
| POST /ai-assistant/generate 返回 taskId | 创建生成任务应返回 ID | 前端 list 回查最新任务 |

### 6.2 后端已有但前端暂未使用

| 接口 | 说明 |
|------|------|
| GET /ai-assistant/compliance/list | 合规审查列表（ParseDetailTabs 可扩展） |
| PUT /ai-assistant/generate/{id}/review | 生成任务审核 |
| GET /ai-assistant/risk/query | 条件查询风险 |

### 6.3 数据库前置条件

- 须执行 `src/server/sql/ai_assistant_alter_ddl.sql` 同步 bid_decision/parse_result_id/check_detail 等字段

---

## 七、find-bugs 审查

| 文件 | 结论 |
|------|------|
| parse/index.vue | 无注入风险；executeParse 同步调用有 loading 态 |
| check/index.vue | blob 导出走 responseType，无路径遍历 |
| ai-assistant-mapper.js | JSON.parse 有 try-catch |
| KbMountBar | API 失败静默降级，不影响主流程 |
| 待关注 | submitCheckApproval 高危问题未修复时后端阻断（符合业务） |
| 待关注 | generate POST 未返回 ID，依赖 list 回查存在并发竞态 |

---

## 八、联调验证点

| 场景 | 验证目标 | 状态 |
|------|----------|------|
| 解析全流程 | 上传→executeParse→parsed→Tab→决策 | 待运行时验证 |
| 生成阻断 | 无 parsed 项目时提示 | ✅ 空列表提示 |
| 生成闭环 | 推荐→executeGenerate→草稿→偏离表导出 | 待运行时验证 |
| 检查六维 | executeCheck→ScoreBar/IssueList 联动 | 待运行时验证 |
| 挂载条 | KbMountBar API/降级 | ✅ 逻辑就绪 |
| 审批联动 | submitCheckApproval 返回 flowNo | 待运行时验证 |

---

*完成时间：2026-06-07*
