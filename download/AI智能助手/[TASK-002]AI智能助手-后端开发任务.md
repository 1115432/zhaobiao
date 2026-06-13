# [TASK-002] AI智能助手 - 后端开发任务

## 一、任务描述

根据概要设计文档，开发AI智能助手模块的后端Java代码，包括Entity、DAO、Service、Controller、DTO各层，实现标书解析、合规检查、偏差分析、风险预警、文件生成、成本核控6个AI功能的后端接口。

## 二、类清单

### 2.1 Entity（实体类）

| 类名 | 作用 |
|------|------|
| BidParseResult | 标书解析结果实体，映射bid_parse_result表 |
| BidCheckReport | 合规检查报告实体，映射bid_check_report表 |
| BidRiskAlert | 风险预警实体，映射bid_risk_alert表 |
| BidGenerateTask | 文件生成任务实体，映射bid_generate_task表 |
| BidCostDetail | 成本明细实体，映射bid_cost_detail表 |

### 2.2 DTO（数据传输对象）

| 类名 | 作用 |
|------|------|
| BidParseResultDTO | 解析结果传输对象，含项目概况、资质要求、评分标准等字段 |
| BidCheckReportDTO | 合规检查报告传输对象，含检查状态、合规/不合规项数、明细 |
| BidDeviationResultDTO | 偏差分析结果传输对象，含偏差项列表及风险等级 |
| BidRiskAlertDTO | 风险预警传输对象，含风险类型、等级、标题、描述、建议 |
| BidGenerateTaskDTO | 文件生成任务传输对象，含文件类型、生成状态、审核状态 |
| BidCostSummaryDTO | 成本汇总传输对象，含预算总额、实际总额、偏差率 |
| BidAiRequestDTO | AI模型调用请求对象，含prompt、模型参数 |

### 2.3 DAO（数据访问层）

| 类名 | 作用 |
|------|------|
| BidParseResultDao | 解析结果数据访问，提供CRUD及按项目查询 |
| BidCheckReportDao | 合规报告数据访问，提供CRUD及按项目/解析结果查询 |
| BidRiskAlertDao | 风险预警数据访问，提供CRUD及按项目/类型/等级查询 |
| BidGenerateTaskDao | 生成任务数据访问，提供CRUD及按项目/状态查询 |
| BidCostDetailDao | 成本明细数据访问，提供CRUD及按项目/类别汇总查询 |

### 2.4 Service（业务服务层）

| 类名 | 作用 |
|------|------|
| BidParseService | 标书解析服务：上传文件→调用AI模型提取信息→保存解析结果 |
| BidCheckService | 合规检查服务：提交投标文件→AI逐项检查→生成合规报告 |
| BidDeviationService | 偏差分析服务：对比招标与投标文件→识别偏差→按风险等级排序 |
| BidRiskService | 风险预警服务：扫描风险因素→生成预警→推送消息和待办 |
| BidGenerateService | 文件生成服务：启动生成任务→AI流式生成→审核→定稿存档 |
| BidCostService | 成本核控服务：保存成本明细→汇总对比→超预算预警 |
| AiModelService | AI模型调用服务（复用已有），统一调用DeepSeek/GLM/Kimi |

### 2.5 Controller（接口控制层）

| 类名 | 作用 |
|------|------|
| BidParseController | 标书解析接口：上传解析、获取结果、确认修正 |
| BidCheckController | 合规检查接口：提交检查、获取报告、获取明细 |
| BidDeviationController | 偏差分析接口：触发分析、获取结果 |
| BidRiskController | 风险预警接口：触发扫描、获取列表、处理预警、订阅通知 |
| BidGenerateController | 文件生成接口：启动生成、SSE流式获取、审核、定稿 |
| BidCostController | 成本核控接口：获取明细、保存明细、获取汇总、获取预警 |

## 三、方法清单

### 3.1 BidParseService

| 方法 | 作用 |
|------|------|
| uploadAndParse(MultipartFile, Long projectId) | 上传招标文件并触发AI解析 |
| getParseResult(Long projectId) | 获取项目解析结果 |
| confirmParseResult(BidParseResultDTO) | 用户确认/修正解析结果 |

### 3.2 BidCheckService

| 方法 | 作用 |
|------|------|
| submitCheck(Long projectId, String bidFileUrl) | 提交投标文件进行合规检查 |
| getCheckReport(Long projectId) | 获取合规检查报告 |
| getCheckDetail(Long id) | 获取检查明细详情 |

### 3.3 BidDeviationService

| 方法 | 作用 |
|------|------|
| analyzeDeviation(Long projectId) | 触发偏差分析（对比招标与投标文件） |
| getDeviationResult(Long projectId) | 获取偏差分析结果 |

### 3.4 BidRiskService

| 方法 | 作用 |
|------|------|
| scanRisk(Long projectId) | 触发风险扫描 |
| getRiskList(Long projectId) | 获取项目风险列表 |
| handleRisk(Long id, String status, Long handlerId) | 处理风险预警 |
| subscribeRisk(Long userId, Long projectId) | 订阅风险预警通知 |

### 3.5 BidGenerateService

| 方法 | 作用 |
|------|------|
| startGenerate(Long projectId, String docType, Long templateId) | 启动文件生成任务 |
| streamGenerate(Long taskId) | SSE流式获取生成内容 |
| reviewGenerate(Long taskId, String reviewStatus, Long reviewerId, String comment) | 审核生成文件 |
| finalizeGenerate(Long taskId) | 定稿存档 |

### 3.6 BidCostService

| 方法 | 作用 |
|------|------|
| getCostDetail(Long projectId) | 获取项目成本明细 |
| saveCostDetail(BidCostDetailDTO) | 保存成本明细 |
| getCostSummary(Long projectId) | 获取成本汇总（预算vs实际） |
| getCostAlert(Long projectId) | 获取成本预警信息 |

## 四、业务规则说明

- AI解析/检查/分析结果仅供参考，用户确认后方可作为正式数据
- 投标文件生成需经审核流程，未经审核不可对外提交
- 成本偏差率超过10%自动触发预警，推送待办任务给项目经理
- 风险等级为"高"的预警必须处理后方可关闭
- AI禁止直连数据库，所有数据操作通过Java后端REST API中转
- AI生成内容时引用bid_knowledge_item，引用后自动增加ref_count
- AI文件生成优先引用bid_template活跃模板，通过bid_template_copy记录引用副本
