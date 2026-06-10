# AI智能助手招标文件解析技术经验

## 数据库

- 核心表：`bid_parse_result`（及 generate/check/risk/deviation/compliance 五表）
- DDL 脚本：`src/server/sql/ai_assistant_ddl.sql`
- 测试数据：项目 1002 关联 parsed/parsing/wait/failed 四种状态

## 接口

- `GET /ai-assistant/parse/list`：`projectId` 可选，不传查全部
- `PUT /ai-assistant/parse/{id}/status?parseStatus=parsing`：已有记录启动解析用此接口，禁止重复 POST

## 前端

- 雪花 ID：`request.js` 解析 JSON 时将 id/projectId 等 15 位以上整型转字符串
- `handleStartParse`：有 `activeFile.id` 时调 `updateParseStatus`，无 id 时才 `startParse`
- `RiskLevelTag`：须支持 `medium`（后端 rawAiResponse 用 medium 非 med）
- `filteredFiles`：搜索匹配 `name` 字段（非 fileName）

## 页面

- 路由：`/ai-assistant/parse`，可选 `?projectId=xxx` 过滤项目
- 详情字段映射：`rawAiResponse` JSON 提供 bidNo/budget/deadline/riskItems；`scoringCriteria` 转 scoreItems 表格
