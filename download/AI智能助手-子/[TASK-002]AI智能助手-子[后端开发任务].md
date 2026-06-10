# [TASK-002] AI智能助手-子 - 后端开发任务

## 一、要做什么？

新增 AI 编排 Service，封装 RAG 检索、外部 AI 调用、结构化落库与状态流转；扩展 AiAssistantController 编排入口；复用现有六套 CRUD Service，完成解析→生成→检查闭环及参标决策回写。

## 二、有哪些类？

### 2.1 AI 编排服务（新增）

| 类名 | 路径 | 作用 |
|------|------|------|
| IAiAssistantOrchestratorService | ruoyi-system/service/ | 编排服务接口 |
| AiAssistantOrchestratorServiceImpl | ruoyi-system/service/impl/ | 编排服务实现 |
| AiParseRequest | ruoyi-system/domain/dto/ | 解析请求 DTO |
| AiParseResultDto | ruoyi-system/domain/dto/ | 解析结果 DTO |
| AiGenerateRequest | ruoyi-system/domain/dto/ | 生成请求 DTO |
| AiCheckRequest | ruoyi-system/domain/dto/ | 检查请求 DTO |

**IAiAssistantOrchestratorService 方法清单**

| 方法 | 作用 |
|------|------|
| executeParse | 招标文件 AI 解析：RAG 检索 → AI 结构化提取 → 批量写 risk/compliance → 更新 parse_status |
| executeGenerate | 投标文件 AI 生成：校验 parsed → AI 生成内容 → 写 deviation → 写 bid_doc_version |
| executeCheck | 文件智能检查：六维 AI 检查 → 汇总评分与 issue 计数 → 写 check_detail 与 compliance |
| submitBidDecision | 参标决策：更新 bid_decision/abandon_reason → 回写 bid_project 状态 |

**executeParse 流程要点**

| 步骤 | 作用 |
|------|------|
| 校验记录存在且状态非 parsing | 防重复触发 |
| 更新状态为 parsing | 标记解析中 |
| 查询项目已挂载知识库 ID 列表 | RAG 检索范围 |
| RAG 向量检索 + 组装 AI 上下文 | 增强解析输入 |
| 调用外部 AI 结构化提取 | 写入 project_summary 等字段 |
| 批量写入 bid_risk_alert、bid_compliance_item | 解析阶段风险/合规 |
| 写入 rag_context、raw_ai_response | 审计留痕 |
| 更新状态为 parsed 或 failed | 完成/失败 |

**executeGenerate 流程要点**

| 步骤 | 作用 |
|------|------|
| 校验 parse_result 状态为 parsed | 生成前置校验 |
| 更新 generate_status 为 generating | 标记生成中 |
| 读取解析结构化字段 + 模板库 + 企业信息库 | AI 输入 |
| AI 生成技术方案/商务响应/目录 | 写入 generated_content |
| 批量写入 bid_deviation_item | 偏离表 |
| 递增 version_no，同步 bid_doc_version | 版本留存 |
| 更新 generate_status 为 completed | 完成 |

**executeCheck 流程要点**

| 步骤 | 作用 |
|------|------|
| 校验 parse_result 存在 | 检查基准 |
| 更新 check_status 为 checking | 标记检查中 |
| 读取解析基准 + 待检查投标文件 | AI 输入 |
| AI 六维检查（complete/consist/error/comply/sensitive/coverage） | 维度评分 |
| 汇总 total_score 与 high/medium/low_issue_count | 列表统计 |
| 写入 check_detail JSON | 明细存储 |
| 批量写入 bid_compliance_item（check_report_id 有值） | 检查阶段合规 |
| 更新 check_status 为 completed | 完成 |

**submitBidDecision 流程要点**

| 步骤 | 作用 |
|------|------|
| 更新 bid_parse_result.bid_decision 与 abandon_reason | 记录决策 |
| 放弃参标 → IBidProjectService 更新项目归档 | 项目状态回写 |
| 决定参标 → 更新项目状态为投标准备中 | 项目状态回写 |

### 2.2 AiAssistantController（修改）

**业务作用**：对外 HTTP 入口，保持现有 CRUD，新增编排触发与业务校验接口。

| 方法 | 路径 | 功能 | 状态 |
|------|------|------|------|
| listParseResult | GET /parse/list | 解析列表 | 引用 |
| getParseResult | GET /parse/{id} | 解析详情 | 引用 |
| addParseResult | POST /parse | 创建解析记录 | 引用 |
| updateParseStatus | PUT /parse/{id}/status | 状态更新 | 引用 |
| executeParse | POST /parse/{id}/execute | 触发 AI 解析 | 新增 |
| submitBidDecision | PUT /parse/{id}/decision | 参标决策 | 新增 |
| listGenerateTask | GET /generate/list | 生成任务列表 | 引用 |
| addGenerateTask | POST /generate | 创建生成任务 | 引用 |
| executeGenerate | POST /generate/{id}/execute | 触发 AI 生成 | 新增 |
| recommendTemplate | GET /generate/recommend | 按解析结果推荐模板 | 新增 |
| exportDeviation | GET /generate/{id}/deviation/export | 偏离表导出 | 新增 |
| listCheckReport | GET /check/list | 检查报告列表 | 引用 |
| addCheckReport | POST /check | 创建检查记录 | 引用 |
| executeCheck | POST /check/{id}/execute | 触发 AI 检查 | 新增 |
| exportCheckReport | GET /check/{id}/export | 导出检查报告 | 新增 |
| submitCheckApproval | POST /check/{id}/submit-approval | 提交协同审批 | 新增 |
| 偏离/合规/风险 CRUD | 现有路径 | 明细维护 | 引用 |

### 2.3 现有 Service 层（引用）

| 类 | 业务职责 | 本次变更 |
|----|----------|----------|
| IBidParseResultService | 解析记录 CRUD、状态更新 | 编排 Service 调用 |
| IBidGenerateTaskService | 生成任务 CRUD | 编排 Service 调用 |
| IBidCheckReportService | 检查报告 CRUD | 编排 Service 调用 |
| IBidRiskAlertService | 风险预警 CRUD、handle | 解析后 batchInsert |
| IBidDeviationItemService | 偏离表 batchInsert | 生成后 batchInsert |
| IBidComplianceItemService | 合规项 batchInsert | 解析/检查后 batchInsert |
| IBidProjectService | 项目状态更新 | 参标决策调用 |
| IBidTemplateMapper | 模板查询 | 推荐模板 |
| IBidDocVersionMapper | 版本写入 | 生成版本留存 |

### 2.4 Entity 修改

| Entity | 作用 |
|--------|------|
| BidParseResult | 同步 bid_decision、abandon_reason、rag_context |
| BidGenerateTask | 同步 parse_result_id、version_no |
| BidCheckReport | 同步 generate_task_id、total_score、issue 计数 |
| BidRiskAlert | 同步 parse_result_id |
| BidComplianceItem | 同步 parse_result_id |

## 三、业务约束

| 约束 | 说明 |
|------|------|
| 闭环约束 | 生成/检查入口无已解析记录时阻断；检查以 parse_result_id 为基准 |
| 防重复 | execute 前校验 parsing/generating/checking 状态 |
| 事务 | 编排方法内事务包裹；AI 失败回写 failed 状态 |
| 分层 | Controller 保持薄层，不直接调 AI |

## 四、接口路径前缀

所有接口前缀：`/ai-assistant`
