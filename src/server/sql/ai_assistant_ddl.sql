-- ============================================================
-- AI智能助手模块 DDL
-- 创建日期：2026-06-06
-- 说明：招标文件解析、文件生成、合规检查、风险预警、偏离表、合规审查
-- ============================================================

USE `ry-vue`;

-- 1. 标书解析结果表
CREATE TABLE IF NOT EXISTS `bid_parse_result` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `file_url` varchar(500) DEFAULT NULL COMMENT '原始文件URL',
  `file_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `parse_status` varchar(20) DEFAULT NULL COMMENT '解析状态（parsing/parsed/failed）',
  `project_summary` text COMMENT '项目概况（AI提取）',
  `qualification_req` text COMMENT '资质要求（AI提取，JSON格式）',
  `scoring_criteria` text COMMENT '评分标准（AI提取，JSON格式）',
  `technical_params` text COMMENT '技术参数（AI提取，JSON格式）',
  `commercial_terms` text COMMENT '商务条款（AI提取，JSON格式）',
  `schedule_req` text COMMENT '工期要求（AI提取，JSON格式）',
  `raw_ai_response` longtext COMMENT 'AI原始响应',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标书解析结果表';

-- 2. 文件生成任务表
CREATE TABLE IF NOT EXISTS `bid_generate_task` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `doc_type` varchar(20) DEFAULT NULL COMMENT '文件类型（technical/business/qualification）',
  `template_id` bigint DEFAULT NULL COMMENT '引用模板ID',
  `generate_status` varchar(20) DEFAULT NULL COMMENT '生成状态（draft/generating/completed/failed）',
  `generated_content` longtext COMMENT '生成内容',
  `file_url` varchar(500) DEFAULT NULL COMMENT '定稿文件URL',
  `review_status` varchar(20) DEFAULT NULL COMMENT '审核状态（pending/approved/rejected）',
  `reviewer_id` bigint DEFAULT NULL COMMENT '审核人ID',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `review_comment` text COMMENT '审核意见',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件生成任务表';

-- 3. 合规检查报告表
CREATE TABLE IF NOT EXISTS `bid_check_report` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID',
  `bid_file_url` varchar(500) DEFAULT NULL COMMENT '投标文件URL',
  `check_status` varchar(20) DEFAULT NULL COMMENT '检查状态（checking/compliant/non_compliant/partial）',
  `total_items` int DEFAULT NULL COMMENT '检查总项数',
  `compliant_items` int DEFAULT NULL COMMENT '合规项数',
  `non_compliant_items` int DEFAULT NULL COMMENT '不合规项数',
  `partial_items` int DEFAULT NULL COMMENT '部分合规项数',
  `check_detail` longtext COMMENT '检查明细（JSON格式）',
  `suggestions` text COMMENT '整改建议',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_parse_result_id` (`parse_result_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规检查报告表';

-- 4. 风险预警表
CREATE TABLE IF NOT EXISTS `bid_risk_alert` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `risk_type` varchar(50) DEFAULT NULL COMMENT '风险类型（qualification/price/schedule/legal）',
  `risk_level` varchar(10) DEFAULT NULL COMMENT '风险等级（high/medium/low）',
  `risk_title` varchar(200) DEFAULT NULL COMMENT '风险标题',
  `risk_description` text COMMENT '风险描述',
  `suggestion` text COMMENT '应对建议',
  `status` varchar(20) DEFAULT 'pending' COMMENT '处理状态（pending/processing/resolved/ignored）',
  `handler_id` bigint DEFAULT NULL COMMENT '处理人ID',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险预警表';

-- 5. 偏离表项
CREATE TABLE IF NOT EXISTS `bid_deviation_item` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `parse_result_id` bigint DEFAULT NULL COMMENT '关联解析结果ID',
  `requirement` text COMMENT '招标要求',
  `response` text COMMENT '投标响应',
  `deviation_type` varchar(20) DEFAULT NULL COMMENT '偏离类型（positive/negative/neutral）',
  `source_chapter` varchar(100) DEFAULT NULL COMMENT '来源章节',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='偏离表项';

-- 6. 合规审查项
CREATE TABLE IF NOT EXISTS `bid_compliance_item` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint DEFAULT NULL COMMENT '关联项目ID',
  `check_report_id` bigint DEFAULT NULL COMMENT '关联检查报告ID',
  `category` varchar(50) DEFAULT NULL COMMENT '审查类别',
  `item_name` varchar(200) DEFAULT NULL COMMENT '审查项名称',
  `status` varchar(20) DEFAULT NULL COMMENT '审查状态（compliant/non_compliant/partial）',
  `detail` text COMMENT '审查详情',
  `suggestion` text COMMENT '整改建议',
  `is_valid` tinyint(1) DEFAULT 1 COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_check_report_id` (`check_report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规审查项';
