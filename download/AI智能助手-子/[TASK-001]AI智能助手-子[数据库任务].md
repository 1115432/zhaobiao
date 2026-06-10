# [TASK-001] AI智能助手-子 - 数据库任务

## 一、要做什么？

在已有六张 AI 智能助手业务表基础上，执行增量 DDL，扩展参标决策、RAG 上下文、生成/检查关联字段及统计字段；同步 Entity 与 Mapper 映射新字段。

## 二、有哪些表？

| 序号 | 表名 | 本次操作 | 说明 |
|------|------|----------|------|
| 1 | bid_parse_result | 修改表 | 新增 bid_decision、abandon_reason、rag_context |
| 2 | bid_generate_task | 修改表 | 新增 parse_result_id、version_no |
| 3 | bid_check_report | 修改表 | 新增 generate_task_id、total_score、high/medium/low_issue_count |
| 4 | bid_risk_alert | 修改表 | 新增 parse_result_id |
| 5 | bid_compliance_item | 修改表 | 新增 parse_result_id |
| 6 | bid_parse_result 等六表 | 引用 | 已在 ry-vue 库部署，无需重建 |

**关联关系**：均以 project_id 关联 bid_project；check_report.parse_result_id 指向解析基准；deviation_item.parse_result_id 指向来源解析。

## 三、DDL 语句

### 3.1 bid_parse_result 扩展

```sql
ALTER TABLE `bid_parse_result`
  ADD COLUMN `bid_decision` varchar(20) DEFAULT 'pending' COMMENT '参标决策 pending/bid/abandon' AFTER `raw_ai_response`,
  ADD COLUMN `abandon_reason` varchar(500) DEFAULT NULL COMMENT '放弃参标原因' AFTER `bid_decision`,
  ADD COLUMN `rag_context` text COMMENT 'RAG检索上下文JSON' AFTER `abandon_reason`;
```

### 3.2 bid_generate_task 扩展

```sql
ALTER TABLE `bid_generate_task`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD COLUMN `version_no` int DEFAULT 1 COMMENT '生成版本号' AFTER `file_url`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);
```

### 3.3 bid_check_report 扩展

```sql
ALTER TABLE `bid_check_report`
  ADD COLUMN `generate_task_id` bigint DEFAULT NULL COMMENT '被检查的生成任务ID' AFTER `parse_result_id`,
  ADD COLUMN `total_score` int DEFAULT NULL COMMENT '综合评分0-100' AFTER `partial_items`,
  ADD COLUMN `high_issue_count` int DEFAULT 0 COMMENT '高危问题数' AFTER `total_score`,
  ADD COLUMN `medium_issue_count` int DEFAULT 0 COMMENT '中级警告数' AFTER `high_issue_count`,
  ADD COLUMN `low_issue_count` int DEFAULT 0 COMMENT '低级提示数' AFTER `medium_issue_count`,
  ADD KEY `idx_generate_task_id` (`generate_task_id`);
```

### 3.4 bid_risk_alert 扩展

```sql
ALTER TABLE `bid_risk_alert`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);
```

### 3.5 bid_compliance_item 扩展

```sql
ALTER TABLE `bid_compliance_item`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID（解析阶段）' AFTER `project_id`;
```

## 四、check_detail JSON 结构约定

存于 bid_check_report.check_detail，不另建表：

| 节点 | 说明 |
|------|------|
| dimensions | 六维评分数组：code/name/score/status/issueCount |
| issues | 问题列表：severity/dim/desc/location/requirement/suggestion |
| coverage | 评分点覆盖：name/score/status |
| historyCompare | 历次检查对比摘要（可选） |

## 五、需同步的 Entity / Mapper

| 类/文件 | 作用 |
|---------|------|
| BidParseResult | 同步 bid_decision、abandon_reason、rag_context 字段 |
| BidGenerateTask | 同步 parse_result_id、version_no 字段 |
| BidCheckReport | 同步 generate_task_id、total_score、high/medium/low_issue_count 字段 |
| BidRiskAlert | 同步 parse_result_id 字段 |
| BidComplianceItem | 同步 parse_result_id 字段 |
| 对应 Mapper.xml | 批量插入与查询映射同步新字段 |

## 六、初始化数据

无需额外初始化数据。bid_decision 默认值 `pending` 已在 DDL 中定义。

## 七、状态枚举参考

| 域 | 字段 | 取值 |
|----|------|------|
| 解析 | parse_status | parsing / parsed / failed |
| 生成 | generate_status | draft / generating / completed / failed |
| 检查 | check_status | checking / completed / failed |
| 参标 | bid_decision | pending / bid / abandon |
| 风险 | risk_level | high / medium / low |
| 风险处理 | status | pending / resolved / ignored |
