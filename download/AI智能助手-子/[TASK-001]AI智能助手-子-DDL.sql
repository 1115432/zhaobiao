-- ============================================================
-- AI智能助手模块 增量 DDL
-- 数据库：ry-vue
-- 执行时间：2026-06-07
-- 说明：扩展参标决策、RAG上下文、生成/检查关联字段及统计字段
-- 约束：无外键约束，子表通过索引关联主表
-- ============================================================

USE `ry-vue`;

-- 1. bid_parse_result 扩展：参标决策与RAG上下文
ALTER TABLE `bid_parse_result`
  ADD COLUMN `bid_decision` varchar(20) DEFAULT 'pending' COMMENT '参标决策 pending/bid/abandon' AFTER `raw_ai_response`,
  ADD COLUMN `abandon_reason` varchar(500) DEFAULT NULL COMMENT '放弃参标原因' AFTER `bid_decision`,
  ADD COLUMN `rag_context` text COMMENT 'RAG检索上下文JSON' AFTER `abandon_reason`;

-- 2. bid_generate_task 扩展：关联解析结果与版本号
ALTER TABLE `bid_generate_task`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD COLUMN `version_no` int DEFAULT 1 COMMENT '生成版本号' AFTER `file_url`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);

-- 3. bid_check_report 扩展：关联生成任务与问题统计
ALTER TABLE `bid_check_report`
  ADD COLUMN `generate_task_id` bigint DEFAULT NULL COMMENT '被检查的生成任务ID' AFTER `parse_result_id`,
  ADD COLUMN `total_score` int DEFAULT NULL COMMENT '综合评分0-100' AFTER `partial_items`,
  ADD COLUMN `high_issue_count` int DEFAULT 0 COMMENT '高危问题数' AFTER `total_score`,
  ADD COLUMN `medium_issue_count` int DEFAULT 0 COMMENT '中级警告数' AFTER `high_issue_count`,
  ADD COLUMN `low_issue_count` int DEFAULT 0 COMMENT '低级提示数' AFTER `medium_issue_count`,
  ADD KEY `idx_generate_task_id` (`generate_task_id`);

-- 4. bid_risk_alert 扩展：关联解析结果
ALTER TABLE `bid_risk_alert`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD KEY `idx_parse_result_id` (`parse_result_id`);

-- 5. bid_compliance_item 扩展：关联解析结果（解析阶段）
ALTER TABLE `bid_compliance_item`
  ADD COLUMN `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID（解析阶段）' AFTER `project_id`;
