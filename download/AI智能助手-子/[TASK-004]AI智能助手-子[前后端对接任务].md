# [TASK-004] AI智能助手-子 - 前后端对接任务

## 一、要做什么？

前端三页（parse/generate/check）及组件已开发完成（Mock 驱动），本任务将 Mock 替换为真实后端 API，完成 AI 智能助手闭环的前后端联调。

**前端现状**：Vue 页面与组件已实现，AiChatPanel 暂保留 Mock；KbMountBar/ParseDetailTabs/CheckScoreBar 等待真实数据。

## 二、有哪些页面/组件/API？

### 2.1 页面改造

| 页面 | 路径 | 改造要点 | 状态 |
|------|------|----------|------|
| 招标文件解析 | views/ai-assistant/parse/index.vue | Mock→真实 API；决策调 decision 接口 | 修改 |
| 投标文件生成 | views/ai-assistant/generate/index.vue | 对接 generate/recommend/deviation | 修改 |
| 文件智能检查 | views/ai-assistant/check/index.vue | 对接 check/execute/export/approval | 修改 |

### 2.2 组件改造

| 组件 | 作用 | 改造 | 状态 |
|------|------|------|------|
| KbMountBar | 展示已挂载知识库 | localStorage→项目挂载 API | 修改 |
| ParseFilePanel | 解析文件列表 | 数据源 listParseFiles | 修改 |
| ParseDetailTabs | 多 Tab 详情 | 风险/合规调后端列表接口 | 修改 |
| AiChatPanel | 右侧 AI 对话 | 暂保留 Mock | 引用 |
| StepBar / GenerateOutlinePanel 等 | 生成步骤与编辑 | generated_content 驱动 | 修改 |
| CheckScoreBar / CheckDimGrid / CheckIssueList | 检查评分与问题 | check_detail JSON 映射 | 修改 |
| ScoreCircle | 动态环形评分 | 按 total_score 渲染 | 引用 |

### 2.3 API 文件

**路径**：`src/front/src/api/ai-assistant/index.js`

| 函数 | 后端路径 | 用途 |
|------|----------|------|
| executeParse(id) | POST /parse/{id}/execute | 启动解析 |
| submitBidDecision(id, data) | PUT /parse/{id}/decision | 参标决策 |
| recommendTemplate(query) | GET /generate/recommend | 模板推荐 |
| executeGenerate(id) | POST /generate/{id}/execute | 启动生成 |
| exportDeviation(id, format) | GET /generate/{id}/deviation/export | 偏离表导出 |
| executeCheck(id) | POST /check/{id}/execute | 启动检查 |
| exportCheckReport(id, params) | GET /check/{id}/export | 报告导出 |
| submitCheckApproval(id) | POST /check/{id}/submit-approval | 提交审批 |

**已有引用接口**：listParseResult、getParseResult、addParseResult、updateParseStatus、listGenerateTask、addGenerateTask、listCheckReport、addCheckReport 及偏离/合规/风险 CRUD。

### 2.4 前端业务流程

**解析页**

| 步骤 | 对接内容 |
|------|----------|
| 加载挂载条 | KbMountBar 调项目知识挂载 API |
| 列表/上传 | listParseFiles + addParseResult |
| 触发解析 | executeParse → 轮询 parse_status |
| 详情 Tab | 风险/合规列表接口 |
| 参标决策 | submitBidDecision |

**生成页**

| 步骤 | 对接内容 |
|------|----------|
| 前置校验 | 无 parsed 记录时阻断提示 |
| 选项目/模板 | recommendTemplate |
| 触发生成 | executeGenerate → 轮询 generate_status |
| 编辑草稿 | generated_content 读写 |
| 偏离表导出 | exportDeviation |
| 跳转检查 | 携带 generate_task_id |

**检查页**

| 步骤 | 对接内容 |
|------|----------|
| 选 generate 版本 | 列表含 generate_task_id |
| 校验解析基准 | parse_result_id 存在 |
| 触发检查 | executeCheck → 轮询 check_status |
| 展示六维结果 | check_detail JSON → CheckScoreBar/CheckDimGrid/CheckIssueList |
| 导出/提交审批 | exportCheckReport、submitCheckApproval |

## 三、联调验证点

| 场景 | 验证目标 |
|------|----------|
| 解析全流程 | 上传→executeParse→状态 parsed→Tab 展示→决策按钮可用 |
| 生成阻断 | 无 parsed 记录进入 generate 页提示 |
| 生成闭环 | 推荐模板→executeGenerate→草稿展示→偏离表导出 |
| 检查六维 | executeCheck→ScoreCircle 与 CheckIssueList 联动 |
| 挂载条 | KbMountBar 与知识库页挂载数据一致 |
| 审批联动 | submitCheckApproval 后在协同与审批模块可见 |
