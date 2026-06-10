# [TASK-002] AI智能助手-子[后端开发任务][服务端开发][AI生成完成]

## 一、任务概述

本次任务在 TASK-001（六表 CRUD + 36 接口）基础上，新增 **AI 编排 Service 层**，实现「招标文件解析 → 投标文件生成 → 文件智能检查」闭环及参标决策回写。

**需求范围**：AI智能助手-子（321585411045937152）  
**关联文档**：[TASK-002] 后端开发任务、详细设计、概要设计

---

## 二、Demo 参考分析

### 2.1 检索过程

| 次序 | keywords | 结果 |
|------|----------|------|
| 1 | （空，size=50） | 14 条系统/个人 Demo |
| 2 | RAG AI orchestrator service | 无命中 |
| 3 | AI assistant bid parse generate | 无命中 |
| 4 | RAG knowledge vector | 无命中 |

### 2.2 选用 Demo：RAG知识库Demo（315771274277638144）

**解压目录**：`E:\Code\bid_cost\download\demo-rag\RAG知识库Demo\RAG知识库Demo\`

**包含文件（43 个）**：

| 目录 | 核心文件 | 逻辑说明 |
|------|----------|----------|
| backend/service | RagKbServiceImpl.java | RAG 知识库 CRUD + MCP 向量检索 mcpSearch |
| backend/service | MilvusServiceImpl.java | Milvus 向量写入与相似度检索 |
| backend/service | ProjectKbMountServiceImpl.java | 项目知识库挂载关系管理 |
| backend/dto | RagMcpSearchRequest/Response | MCP 检索请求/响应结构 |
| backend/entity | ProjectKbMount, RagKnowledgeBase | 挂载与知识库实体 |
| frontend/api | ragKbApi.js, projectKbMountApi.js | 前端 API 封装 |

### 2.3 与当前任务关联性

- **RagKbServiceImpl.mcpSearch**：参考其「按项目挂载库 → 向量检索 → 返回片段」流程，本任务在 `AiRagContextServiceImpl` 中先用 `IKnowledgeService.searchKnowledge` 关键词检索实现，预留 Milvus 替换点
- **ProjectKbMount**：解析页「已挂载知识库」的数据模型参考，后续前端 KbMountBar 对接
- **编排分层**：Demo 将 RAG/AI 与 Controller 分离，与本任务 `IAiAssistantOrchestratorService` 设计一致

---

## 三、开发步骤

### 步骤 1：数据库增量 DDL

- 新建 `src/server/sql/ai_assistant_alter_ddl.sql`
- 扩展 5 张表共 11 个字段（bid_decision、rag_context、parse_result_id、version_no、total_score 等）

### 步骤 2：Entity + Mapper 同步

- 修改 5 个 Entity 类新增字段及 Getter/Setter
- 同步 5 个 Mapper XML 的 resultMap、selectVo、insert、update

### 步骤 3：新增 DTO

- `AiParseRequest` / `AiParseResultDto` / `AiGenerateRequest` / `AiCheckRequest` / `AiBidDecisionRequest`

### 步骤 4：AI/RAG 适配层

- `IAiExternalClient` + `AiExternalClientImpl`：Mock 结构化解析/生成/检查 JSON
- `IAiRagContextService` + `AiRagContextServiceImpl`：知识库关键词检索组装 RAG 上下文

### 步骤 5：编排 Service

- `IAiAssistantOrchestratorService` + `AiAssistantOrchestratorServiceImpl`
- 实现 executeParse / executeGenerate / executeCheck / submitBidDecision / recommendTemplate / exportDeviation / exportCheckReport / submitCheckApproval

### 步骤 6：Controller 扩展

- `AiAssistantController` 新增 8 个编排入口（execute/decision/recommend/export/approval）

### 步骤 7：编译验证

- `mvn compile -pl ruoyi-system,ruoyi-admin -am` → **BUILD SUCCESS**
- 注：`mvn clean install` 因 `ruoyi-admin.jar` 被占用未能 complete clean，compile 已通过

---

## 四、变更文件清单

### 4.1 新增文件

| 文件 | 说明 |
|------|------|
| sql/ai_assistant_alter_ddl.sql | 增量 DDL |
| domain/dto/AiParseRequest.java | 解析请求 DTO |
| domain/dto/AiParseResultDto.java | 解析结果 DTO |
| domain/dto/AiGenerateRequest.java | 生成请求 DTO |
| domain/dto/AiCheckRequest.java | 检查请求 DTO |
| domain/dto/AiBidDecisionRequest.java | 参标决策 DTO |
| service/IAiAssistantOrchestratorService.java | 编排接口 |
| service/impl/AiAssistantOrchestratorServiceImpl.java | 编排实现 |
| service/IAiExternalClient.java | AI 客户端接口 |
| service/impl/AiExternalClientImpl.java | AI Mock 实现 |
| service/IAiRagContextService.java | RAG 检索接口 |
| service/impl/AiRagContextServiceImpl.java | RAG 检索实现 |
| download/.../[接口文档]AI智能助手编排接口.md | 编排接口文档 |

### 4.2 修改文件

| 文件 | 变更 |
|------|------|
| domain/BidParseResult.java | +bidDecision/abandonReason/ragContext |
| domain/BidGenerateTask.java | +parseResultId/versionNo |
| domain/BidCheckReport.java | +generateTaskId/totalScore/issueCount |
| domain/BidRiskAlert.java | +parseResultId |
| domain/BidComplianceItem.java | +parseResultId |
| mapper/system/BidParseResultMapper.xml | 字段映射 |
| mapper/system/BidGenerateTaskMapper.xml | 字段映射 |
| mapper/system/BidCheckReportMapper.xml | 字段映射 |
| mapper/system/BidRiskAlertMapper.xml | 字段映射 |
| mapper/system/BidComplianceItemMapper.xml | 字段映射 |
| ruoyi-admin/.../AiAssistantController.java | +8 编排接口 |

### 4.3 数据库

| 脚本 | 说明 |
|------|------|
| ai_assistant_alter_ddl.sql | 11 个 ALTER 字段，需在 ry-vue 库手动执行 |

---

## 五、新增 API 一览

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /parse/{id}/execute | 触发 AI 解析 |
| PUT | /parse/{id}/decision | 参标决策 |
| POST | /generate/{id}/execute | 触发 AI 生成 |
| GET | /generate/recommend | 模板推荐 |
| GET | /generate/{id}/deviation/export | 偏离表导出 |
| POST | /check/{id}/execute | 触发 AI 检查 |
| GET | /check/{id}/export | 检查报告导出 |
| POST | /check/{id}/submit-approval | 提交审批 |

---

## 六、质量检查

### 6.1 技术经理视角

| 检查项 | 结论 |
|--------|------|
| 分层架构 | Controller 薄层，AI/RAG/落库均在编排 Service |
| 事务边界 | executeParse/Generate/Check/Decision 均 @Transactional |
| 防重复 | parsing/generating/checking 状态拦截 |
| 闭环约束 | 生成/检查入口校验 parsed 记录 |
| 可扩展性 | IAiExternalClient 可替换真实大模型 HTTP 调用 |

### 6.2 产品经理视角

| 检查项 | 结论 |
|--------|------|
| 解析→生成→检查串行 | 已实现，无解析则阻断 |
| 参标决策回写 | abandon→已放弃；bid→记录决策 |
| 六维检查 | complete/consist/error/comply/sensitive/coverage |
| 偏离表/报告导出 | CSV/文本导出已实现 |
| 提交审批 | 对接 IApprovalFlowService，高危问题未修复时阻断 |

### 6.3 find-bugs 审查

| 文件 | 结论 |
|------|------|
| AiAssistantOrchestratorServiceImpl | 无 SQL 注入；状态机校验完整 |
| AiAssistantController | 导出接口无路径遍历风险 |
| AiExternalClientImpl | Mock 模式，无外部密钥泄露 |
| 待关注 | submit-approval 在 Mock 检查产生 3 个高危问题时会被阻断（符合业务规则） |
| 待关注 | RAG 当前为关键词检索降级，生产需接入 Milvus |

---

## 七、后续建议

1. 执行 `ai_assistant_alter_ddl.sql` 同步数据库字段
2. 配置真实 AI endpoint 替换 `AiExternalClientImpl`
3. 接入 RAG 向量检索模块替换关键词降级方案
4. 前端 parse/generate/check 三页 Mock 改真实 API 对接

---

*完成时间：2026-06-07*
