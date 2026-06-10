-- ============================================================
-- AI智能助手-子 增量 DDL（在已有六表基础上执行）
-- 创建日期：2026-06-07
-- ============================================================

USE `ry-vue`;

-- bid_parse_result 扩展：参标决策 + RAG上下文
ALTER TABLE `bid_parse_result`
  ADD COLUMN IF NOT EXISTS `bid_decision` varchar(20) DEFAULT 'pending' COMMENT '参标决策 pending/bid/abandon' AFTER `raw_ai_response`,
  ADD COLUMN IF NOT EXISTS `abandon_reason` varchar(500) DEFAULT NULL COMMENT '放弃参标原因' AFTER `bid_decision`,
  ADD COLUMN IF NOT EXISTS `rag_context` text COMMENT 'RAG检索上下文JSON' AFTER `abandon_reason`;

-- bid_generate_task 扩展：解析关联 + 版本号
ALTER TABLE `bid_generate_task`
  ADD COLUMN IF NOT EXISTS `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`,
  ADD COLUMN IF NOT EXISTS `version_no` int DEFAULT 1 COMMENT '生成版本号' AFTER `file_url`;

ALTER TABLE `bid_generate_task` ADD KEY IF NOT EXISTS `idx_parse_result_id` (`parse_result_id`);

-- bid_check_report 扩展：生成任务关联 + 评分统计
ALTER TABLE `bid_check_report`
  ADD COLUMN IF NOT EXISTS `generate_task_id` bigint DEFAULT NULL COMMENT '被检查的生成任务ID' AFTER `parse_result_id`,
  ADD COLUMN IF NOT EXISTS `total_score` int DEFAULT NULL COMMENT '综合评分0-100' AFTER `partial_items`,
  ADD COLUMN IF NOT EXISTS `high_issue_count` int DEFAULT 0 COMMENT '高危问题数' AFTER `total_score`,
  ADD COLUMN IF NOT EXISTS `medium_issue_count` int DEFAULT 0 COMMENT '中级警告数' AFTER `high_issue_count`,
  ADD COLUMN IF NOT EXISTS `low_issue_count` int DEFAULT 0 COMMENT '低级提示数' AFTER `medium_issue_count`;

ALTER TABLE `bid_check_report` ADD KEY IF NOT EXISTS `idx_generate_task_id` (`generate_task_id`);

-- bid_risk_alert 扩展：解析阶段归属
ALTER TABLE `bid_risk_alert`
  ADD COLUMN IF NOT EXISTS `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID' AFTER `project_id`;

ALTER TABLE `bid_risk_alert` ADD KEY IF NOT EXISTS `idx_risk_parse_result_id` (`parse_result_id`);

-- bid_compliance_item 扩展：解析阶段归属
ALTER TABLE `bid_compliance_item`
  ADD COLUMN IF NOT EXISTS `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID（解析阶段）' AFTER `project_id`;
