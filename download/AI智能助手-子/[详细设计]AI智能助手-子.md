# [详细设计]AI智能助手-子

## 文档信息

| 项目 | 内容 |
|------|------|
| 所属平台 | AI 智能招投标成本核控综合管理平台 |
| 所属模块 | AI 智能助手（子需求） |
| 端类型 | PC 端 |
| 文档版本 | v1.0 |
| 创建日期 | 2026-06-07 |
| 关联需求 | AI智能助手-子（321585411045937152） |

---

## 1. 概述

### 1.1 文档目的

在需求文档、概要设计与原型约束下，明确「招标文件解析 → 投标文件生成 → 文件智能检查」闭环的实现方案，指导前后端对接与 AI/RAG 联动开发。

### 1.2 系统范围

| 子模块 | 范围说明 | 状态 |
|--------|----------|------|
| 招标文件解析 | 上传、RAG 辅助解析、结构化展示、参标决策 | 后端 CRUD 已有；前端 Mock；AI/RAG 编排待建 |
| 投标文件生成 | 解析前置校验、模板推荐、AI 生成、偏离表、版本留存 | 后端 CRUD 已有；前端 Mock；AI 生成待建 |
| 文件智能检查 | 解析基准六维检查、评分、问题列表、报告导出、提交审批 | 后端 CRUD 已有；前端 Mock；AI 检查待建 |

### 1.3 设计原则

- **复用优先**：六张业务表、AiAssistantController、六套 Service/Mapper、前端三页及组件均已存在，**（引用）** 不重复建表建 Controller。
- **不发散**：功能边界严格对齐需求文档 3.1~3.3 与概要设计 1.2 差异表，不扩展竞对分析、中标预测等无关能力。
- **闭环约束**：生成/检查入口无已解析记录时阻断；检查以 parse_result_id 为基准。
- **分层清晰**：Controller 保持薄层；AI 调用、RAG 检索、批量落库归入编排 Service **（新增）**。

### 1.4 现状与复用清单

| 资源 | 路径/说明 | 复用方式 |
|------|-----------|----------|
| AiAssistantController | `ruoyi-admin/.../AiAssistantController.java` | **（引用）** 扩展编排入口 |
| IBidParseResultService 等六套 Service | `ruoyi-system/service/` | **（引用）** |
| 六张业务表 | `sql/ai_assistant_ddl.sql`，库中已存在 | **（引用）** 少量字段扩展 |
| 前端 API | `src/front/src/api/ai-assistant/index.js` | **（引用）** |
| parse/generate/check 页面及组件 | `src/front/src/views/ai-assistant/` | **（修改）** Mock 改真实接口 |
| IBidProjectService | 项目状态更新 | **（引用）** 参标决策回写 |
| IBidTemplateMapper | 模板库 | **（引用）** 模板推荐 |
| bid_doc_version | 版本管理表 | **（引用）** 生成版本留存 |
| IBidApprovalFlowService | 协同与审批 | **（引用）** 检查报告提交审批 |
| RAG 检索 | 知识库模块 | **（引用）** 解析时向量检索 |

---

## 2. 数据库设计

### 2.1 已有表 **（引用）**

六张表已在 `ry-vue` 库部署，字段与 `src/server/sql/ai_assistant_ddl.sql` 一致，**无需重建**。

| 表名 | 业务作用 |
|------|----------|
| bid_parse_result | 招标文件解析记录及 AI 结构化字段 |
| bid_generate_task | 投标文件生成任务与草稿内容 |
| bid_check_report | 智能检查报告主表 |
| bid_risk_alert | 解析阶段风险预警 |
| bid_deviation_item | 偏离表明细 |
| bid_compliance_item | 解析合规项 + 检查审查项（靠 check_report_id 区分场景） |

**关联关系**：均以 project_id 关联 bid_project；check_report.parse_result_id 指向解析基准；deviation_item.parse_result_id 指向来源解析。

### 2.2 修改表 <span style="color:yellow">（修改）</span>

#### 2.2.1 bid_parse_result

| 新增字段 | 类型 | 说明 |
|----------|------|------|
| bid_decision | varchar(20) | 参标决策：pending/bid/abandon |
| abandon_reason | varchar(500) | 放弃参标原因 |
| rag_context | text | RAG 检索片段摘要 JSON，供审计 |

**修改原因**：需求要求参标决策回写项目档案；RAG 上下文需留痕。  
**影响**：BidParseResult、BidParseResultMapper.xml、parse 页 handleDecision、编排 Service 写入。

#### 2.2.2 bid_generate_task

| 新增字段 | 类型 | 说明 |
|----------|------|------|
| parse_result_id | bigint | 关联解析记录，生成前置校验 |
| version_no | int | 本次生成版本号，关联 bid_doc_version |

**修改原因**：概要设计要求基于解析结果生成并留存版本。  
**影响**：BidGenerateTask、Mapper、generate 页选项目逻辑。

#### 2.2.3 bid_check_report

| 新增字段 | 类型 | 说明 |
|----------|------|------|
| generate_task_id | bigint | 被检查的投标文件版本（生成任务 ID） |
| total_score | int | 综合评分 0-100 |
| high_issue_count | int | 高危问题数 |
| medium_issue_count | int | 中级警告数 |
| low_issue_count | int | 低级提示数 |

**修改原因**：检查页原型展示综合评分与分级统计；check_detail JSON 存维度明细，统计字段便于列表与历史对比。  
**影响**：BidCheckReport、Mapper、check 页 CheckScoreBar/CheckIssueList。

#### 2.2.4 bid_risk_alert / bid_compliance_item

| 表 | 新增字段 | 说明 |
|----|----------|------|
| bid_risk_alert | parse_result_id bigint | 解析阶段风险归属 |
| bid_compliance_item | parse_result_id bigint | 解析阶段合规项归属（check_report_id 为空时） |

**修改原因**：解析完成批量写入风险/合规项时需关联解析记录，与检查阶段数据区分。  
**影响**：对应 Entity、Mapper 批量插入逻辑。

### 2.3 完整 DDL

```sql
-- ============================================================
-- AI智能助手-子 增量 DDL（在已有六表基础上执行）
-- ============================================================

USE `ry-vue`;

-- bid_parse_result 扩展
ALTER TABLE `bid_parse_result`
  ADD COLUMN `bid_decision` varchar(20) DEFAULT 'pending' COMMENT '参标决策 pending/bid/abandon' AFTER `raw_ai_response`,
  ADD COLUMN `abandon_reason` varchar(500) DEFAULT NULL COMMENT '放弃参标原因' AFTER `bid_decision`,
  ADD COLUMN `rag_context` text COMMENT 'RAG检索上下文JSON' AFTER `abandon_reason`;

-- bid_generate_task 扩展
ALTER TABLE `bid_generate_task`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD COLUMN `version_no` int DEFAULT 1 COMMENT '生成版本号' AFTER `file_url`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);

-- bid_check_report 扩展
ALTER TABLE `bid_check_report`
  ADD COLUMN `generate_task_id` bigint DEFAULT NULL COMMENT '被检查的生成任务ID' AFTER `parse_result_id`,
  ADD COLUMN `total_score` int DEFAULT NULL COMMENT '综合评分0-100' AFTER `partial_items`,
  ADD COLUMN `high_issue_count` int DEFAULT 0 COMMENT '高危问题数' AFTER `total_score`,
  ADD COLUMN `medium_issue_count` int DEFAULT 0 COMMENT '中级警告数' AFTER `high_issue_count`,
  ADD COLUMN `low_issue_count` int DEFAULT 0 COMMENT '低级提示数' AFTER `medium_issue_count`,
  ADD KEY `idx_generate_task_id` (`generate_task_id`);

-- bid_risk_alert 扩展
ALTER TABLE `bid_risk_alert`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);

-- bid_compliance_item 扩展
ALTER TABLE `bid_compliance_item`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID（解析阶段）' AFTER `project_id`;
```

**check_detail JSON 结构约定**（存于 bid_check_report.check_detail，不另建表）：

| 节点 | 说明 |
|------|------|
| dimensions | 六维评分数组：code/name/score/status/issueCount |
| issues | 问题列表：severity/dim/desc/location/requirement/suggestion |
| coverage | 评分点覆盖：name/score/status |
| historyCompare | 历次检查对比摘要（可选） |

---

## 3. 后端设计

### 3.1 AI 编排服务 <span style="color:red">（新增）</span>

**职责**：封装「RAG 检索 → 外部 AI 调用 → 结构化落库 → 状态流转」，Controller 不直接调 AI。

| 类型 | 类名 | 路径 |
|------|------|------|
| Service 接口 | IAiAssistantOrchestratorService | ruoyi-system/service/ |
| ServiceImpl | AiAssistantOrchestratorServiceImpl | ruoyi-system/service/impl/ |
| DTO | AiParseRequest / AiParseResultDto | ruoyi-system/domain/dto/ |
| DTO | AiGenerateRequest / AiCheckRequest | 同上 |

**相似类**：无。现有 IBidParseResultService 仅 CRUD，不含 AI/RAG。  
**不可复用原因**：AI 调用、异步状态、批量写 risk/compliance/deviation 跨多 Service，需独立编排层。  
**必须新增原因**：概要设计路径 1~4 均要求后端统一编排，避免 Controller 膨胀。

#### 3.1.1 executeParse — 招标文件解析

**输入**：parseResultId、projectId、fileUrl  
**输出**：更新后的 BidParseResult

**流程**：
```
第1步：校验记录存在且状态非 parsing
第2步：更新状态为 parsing
第3步：查询项目已挂载知识库 ID 列表
第4步：对招标文件关键段落做 RAG 向量检索
第5步：组装 AI 上下文（文件内容 + RAG 片段）
第6步：调用外部 AI 服务做结构化提取
第7步：写入 project_summary / qualification_req / scoring_criteria 等字段
第8步：解析 AI 响应中的风险项，批量写入 bid_risk_alert
第9步：解析合规审查项，批量写入 bid_compliance_item（parse_result_id 有值）
第10步：写入 rag_context、raw_ai_response
第11步：更新状态为 parsed；失败则 failed
```

**调用方**：AiAssistantController POST `/parse/{id}/execute` **（新增接口）**

#### 3.1.2 executeGenerate — 投标文件生成

**输入**：generateTaskId、templateId、parseResultId  
**输出**：BidGenerateTask（含 generated_content）

**流程**：
```
第1步：校验 parse_result 状态为 parsed
第2步：更新 generate_status 为 generating
第3步：读取解析结构化字段作为 AI 输入
第4步：从模板库获取模板结构
第5步：从企业信息库匹配资质/业绩/人员数据
第6步：调用 AI 生成技术方案、商务响应、目录结构
第7步：生成偏离表条目，批量写入 bid_deviation_item
第8步：写入 generated_content、file_url
第9步：递增 version_no，同步写入 bid_doc_version
第10步：更新 generate_status 为 completed
```

**调用方**：POST `/generate/{id}/execute` **（新增）**

#### 3.1.3 executeCheck — 文件智能检查

**输入**：checkReportId、parseResultId、generateTaskId、bidFileUrl  
**输出**：BidCheckReport

**流程**：
```
第1步：校验 parse_result 存在
第2步：更新 check_status 为 checking
第3步：读取解析基准（资质/评分/废标项等）
第4步：读取待检查投标文件内容
第5步：调用 AI 执行六维检查（完整性/一致性/常见错误/合规/敏感/评分覆盖）
第6步：汇总 total_score 与分级 issue 计数
第7步：写入 check_detail JSON
第8步：批量写入 bid_compliance_item（check_report_id 有值）
第9步：更新 check_status 为 completed
```

**调用方**：POST `/check/{id}/execute` **（新增）**

#### 3.1.4 submitBidDecision — 参标决策

**输入**：parseResultId、decision(bid/abandon)、reason  
**输出**：AjaxResult

**流程**：
```
第1步：更新 bid_parse_result.bid_decision 与 abandon_reason
第2步：放弃参标 → 调用 IBidProjectService 更新项目状态为归档并记录原因
第3步：决定参标 → 更新项目状态为投标准备中
```

**调用方**：PUT `/parse/{id}/decision` **（新增）**

### 3.2 AiAssistantController <span style="color:yellow">（修改）</span>

**业务作用**：对外 HTTP 入口，保持现有 CRUD，新增编排触发与业务校验接口。

| 方法 | 路径 | 功能 | 状态 |
|------|------|------|------|
| listParseResult | GET /parse/list | 解析列表 | **（引用）** |
| getParseResult | GET /parse/{id} | 解析详情 | **（引用）** |
| addParseResult | POST /parse | 创建解析记录 | **（引用）** |
| updateParseStatus | PUT /parse/{id}/status | 状态更新 | **（引用）** |
| executeParse | POST /parse/{id}/execute | 触发 AI 解析 | **（新增）** |
| submitBidDecision | PUT /parse/{id}/decision | 参标决策 | **（新增）** |
| listGenerateTask | GET /generate/list | 生成任务列表 | **（引用）** |
| addGenerateTask | POST /generate | 创建生成任务 | **（引用）** |
| executeGenerate | POST /generate/{id}/execute | 触发 AI 生成 | **（新增）** |
| recommendTemplate | GET /generate/recommend | 按解析结果推荐模板 | **（新增）** |
| exportDeviation | GET /generate/{id}/deviation/export | 偏离表导出 | **（新增）** |
| listCheckReport | GET /check/list | 检查报告列表 | **（引用）** |
| addCheckReport | POST /check | 创建检查记录 | **（引用）** |
| executeCheck | POST /check/{id}/execute | 触发 AI 检查 | **（新增）** |
| exportCheckReport | GET /check/{id}/export | 导出检查报告 | **（新增）** |
| submitCheckApproval | POST /check/{id}/submit-approval | 提交协同审批 | **（新增）** |
| 偏离/合规/风险 CRUD | 现有路径 | 明细维护 | **（引用）** |

**修改影响分析**：
- **调用方**：前端 `api/ai-assistant/index.js` 三页面、协同审批模块接收 submit-approval。
- **正确性**：编排方法内事务包裹；AI 失败回写 failed 状态；execute 前校验 parsing/generating/checking 防重复。
- **影响范围**：仅 AI 智能助手模块，不改动其他 Controller。

### 3.3 现有 Service 层 **（引用）**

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

**Entity 修改**：BidParseResult、BidGenerateTask、BidCheckReport、BidRiskAlert、BidComplianceItem 同步 2.2 新增字段 **（修改）**。

---

## 4. 前端设计

### 4.1 页面改造总览

| 页面 | 路径 | 改造要点 | 状态 |
|------|------|----------|------|
| 招标文件解析 | views/ai-assistant/parse/index.vue | Mock→真实 API；决策调 decision 接口 | **（修改）** |
| 投标文件生成 | views/ai-assistant/generate/index.vue | 对接 generate/recommend/deviation | **（修改）** |
| 文件智能检查 | views/ai-assistant/check/index.vue | 对接 check/execute/export/approval | **（修改）** |

### 4.2 组件改造

| 组件 | 作用 | 改造 | 状态 |
|------|------|------|------|
| KbMountBar | 展示已挂载知识库 | localStorage→项目挂载 API | **（修改）** |
| ParseFilePanel | 解析文件列表 | 数据源 listParseFiles | **（修改）** |
| ParseDetailTabs | 多 Tab 详情 | 风险/合规调后端列表接口 | **（修改）** |
| AiChatPanel | 右侧 AI 对话 | 暂保留 Mock | **（引用）** |
| StepBar / GenerateOutlinePanel 等 | 生成步骤与编辑 | generated_content 驱动 | **（修改）** |
| CheckScoreBar / CheckDimGrid / CheckIssueList | 检查评分与问题 | check_detail JSON 映射 | **（修改）** |
| ScoreCircle | 动态环形评分 | 按 total_score 渲染 | **（引用）** |

### 4.3 API 文件 <span style="color:yellow">（修改）</span>

路径：`src/front/src/api/ai-assistant/index.js`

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

**Mock 替换**：parse/generate/check 三页分别改用上表函数及已有 list/start/update 接口。

### 4.4 前端业务流程

**解析页**：加载挂载条 → 列表 → 上传创建 → executeParse → 轮询状态 → 详情 Tab → 参标决策。

**生成页**：校验已 parsed → 选项目 → 推荐模板 → executeGenerate → 编辑草稿 → 导出偏离表 → 跳转检查。

**检查页**：选 generate 版本 → 校验解析基准 → executeCheck → 展示六维结果 → 导出/提交审批。

---

## 5. 接口示例

### 5.1 触发招标文件解析

```
POST /ai-assistant/parse/321837256846823424/execute

响应：{"code":200,"msg":"解析任务已启动"}
```

### 5.2 参标决策

```
PUT /ai-assistant/parse/321837256846823424/decision
{"decision":"abandon","reason":"预算不足"}

响应：{"code":200,"msg":"已放弃参标"}
```

### 5.3 触发投标文件生成

```
POST /ai-assistant/generate/{taskId}/execute
{"templateId":"318945245290516480","parseResultId":"321837256846823424"}

响应：{"code":200,"data":{"generateStatus":"generating"}}
```

### 5.4 触发智能检查

```
POST /ai-assistant/check/{reportId}/execute
{"parseResultId":"xxx","generateTaskId":"yyy","bidFileUrl":"/uploads/bid_v1.4.docx"}

响应：{"code":200,"data":{"totalScore":82,"checkStatus":"completed"}}
```

### 5.5 提交检查报告审批

```
POST /ai-assistant/check/{reportId}/submit-approval

响应：{"code":200,"data":{"flowId":"审批流程实例ID"}}
```

---

## 6. 测试

### 6.1 自动化集成测试（Chrome DevTools）

路径：`tests/ai-assistant-e2e.spec.js` **（新增）**

| 场景 | 验证点 |
|------|--------|
| 解析全流程 | 上传→解析完成→Tab 展示→决策按钮 |
| 生成阻断 | 无 parsed 记录进入 generate 页提示 |
| 检查六维 | 重新检查→评分环与问题列表联动 |
| 挂载条 | KbMountBar 展示与知识库页一致 |

### 6.2 自动化接口测试（Pytest）

路径：`pytest/test_ai_assistant.py` **（新增）**

| 用例 | 验证点 |
|------|--------|
| parse CRUD + execute | 状态 parsing→parsed |
| generate 前置校验 | 无 parse_result_id 返回 400 |
| check execute | check_detail 含六维结构 |
| decision | bid_decision 与项目状态同步 |

### 6.3 人工业务测试

- 解析→生成→检查串行闭环
- 偏离表 Excel/Word 导出格式
- 检查报告 PDF 导出内容完整性
- 提交审批后在协同与审批模块可见

---

## 7. 开发任务

| 任务 | 优先级 | 说明 |
|------|--------|------|
| 执行 2.3 增量 DDL | P0 | 字段扩展 |
| Entity/Mapper 同步新字段 | P0 | 六实体 + XML |
| 新增 IAiAssistantOrchestratorService | P0 | AI/RAG 编排 |
| Controller 新增 execute/decision 等接口 | P0 | 3.2 表 |
| parse 页 Mock→API | P0 | 含 KbMountBar |
| generate 页 Mock→API | P0 | 含模板推荐、偏离导出 |
| check 页 Mock→API | P0 | 含导出、提交审批 |
| api/ai-assistant 扩展 | P0 | 4.3 函数 |
| 外部 AI 服务适配层 | P1 | 可配置 endpoint |
| Pytest + E2E | P1 | 6 章 |

---

## 8. 附录

### 8.1 状态枚举

| 域 | 字段 | 取值 |
|----|------|------|
| 解析 | parse_status | parsing / parsed / failed |
| 生成 | generate_status | draft / generating / completed / failed |
| 检查 | check_status | checking / completed / failed |
| 参标 | bid_decision | pending / bid / abandon |
| 风险 | risk_level | high / medium / low |
| 风险处理 | status | pending / resolved / ignored |

### 8.2 check_detail.dimensions 编码

| code | 名称 |
|------|------|
| complete | 完整性检查 |
| consist | 一致性检查 |
| error | 常见错误检测 |
| comply | 合规性审查 |
| sensitive | 敏感信息检查 |
| coverage | 评分点覆盖分析 |

### 8.3 参考文档

| 文档 | 文件序号 |
|------|----------|
| 需求文件 | 321837256846823424 |
| 概要设计 | 321845683371331584 |
| 业务流程图 | 321846980040413184 |
| 时序图 | 321846980065579008 |
| ER 图 | 321846980065579009 |
| 类图 | 321846980073967616 |
| 原型-解析 | 321837263046004736 |
| 原型-检查 | 321227619189608448 |
| 原型-生成 | 321227615846748160 |

---

*文档版本：v1.0 | 创建日期：2026-06-07*
