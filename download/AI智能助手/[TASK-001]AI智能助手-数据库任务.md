# [TASK-001] AI智能助手 - 数据库任务

## 一、任务描述

根据概要设计文档，创建AI智能助手模块所需的5张新增数据库表，并初始化必要的基础数据。

## 二、建表清单

### 2.1 bid_parse_result（标书解析结果表）

```sql
CREATE TABLE `bid_parse_result` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint NOT NULL COMMENT '关联项目ID',
  `file_url` varchar(500) DEFAULT NULL COMMENT '原始文件URL',
  `file_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `parse_status` varchar(20) NOT NULL DEFAULT 'parsing' COMMENT '解析状态（parsing/parsed/failed）',
  `project_summary` text COMMENT '项目概况（AI提取）',
  `qualification_req` text COMMENT '资质要求（AI提取，JSON格式）',
  `scoring_criteria` text COMMENT '评分标准（AI提取，JSON格式）',
  `technical_params` text COMMENT '技术参数（AI提取，JSON格式）',
  `commercial_terms` text COMMENT '商务条款（AI提取，JSON格式）',
  `schedule_req` text COMMENT '工期要求（AI提取，JSON格式）',
  `raw_ai_response` longtext COMMENT 'AI原始响应',
  `is_valid` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_parse_project` (`project_id`),
  KEY `idx_parse_status` (`parse_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标书解析结果表';
```

### 2.2 bid_check_report（合规检查报告表）

```sql
CREATE TABLE `bid_check_report` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint NOT NULL COMMENT '关联项目ID',
  `parse_result_id` bigint NOT NULL COMMENT '关联解析结果ID',
  `bid_file_url` varchar(500) DEFAULT NULL COMMENT '投标文件URL',
  `check_status` varchar(20) NOT NULL DEFAULT 'checking' COMMENT '检查状态（checking/compliant/non_compliant/partial）',
  `total_items` int DEFAULT '0' COMMENT '检查总项数',
  `compliant_items` int DEFAULT '0' COMMENT '合规项数',
  `non_compliant_items` int DEFAULT '0' COMMENT '不合规项数',
  `partial_items` int DEFAULT '0' COMMENT '部分合规项数',
  `check_detail` longtext COMMENT '检查明细（JSON格式）',
  `suggestions` text COMMENT '整改建议',
  `is_valid` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_check_project` (`project_id`),
  KEY `idx_check_parse` (`parse_result_id`),
  KEY `idx_check_status` (`check_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规检查报告表';
```

### 2.3 bid_risk_alert（风险预警表）

```sql
CREATE TABLE `bid_risk_alert` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint NOT NULL COMMENT '关联项目ID',
  `risk_type` varchar(50) NOT NULL COMMENT '风险类型（qualification/price/schedule/legal）',
  `risk_level` varchar(10) NOT NULL COMMENT '风险等级（high/medium/low）',
  `risk_title` varchar(200) NOT NULL COMMENT '风险标题',
  `risk_description` text COMMENT '风险描述',
  `suggestion` text COMMENT '应对建议',
  `status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT '处理状态（pending/processing/resolved/ignored）',
  `handler_id` bigint DEFAULT NULL COMMENT '处理人ID',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `is_valid` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_risk_project` (`project_id`),
  KEY `idx_risk_type_level` (`risk_type`, `risk_level`),
  KEY `idx_risk_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险预警表';
```

### 2.4 bid_generate_task（文件生成任务表）

```sql
CREATE TABLE `bid_generate_task` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint NOT NULL COMMENT '关联项目ID',
  `doc_type` varchar(20) NOT NULL COMMENT '文件类型（technical/business/qualification）',
  `template_id` bigint DEFAULT NULL COMMENT '引用模板ID',
  `generate_status` varchar(20) NOT NULL DEFAULT 'draft' COMMENT '生成状态（draft/generating/completed/failed）',
  `generated_content` longtext COMMENT '生成内容',
  `file_url` varchar(500) DEFAULT NULL COMMENT '定稿文件URL',
  `review_status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT '审核状态（pending/approved/rejected）',
  `reviewer_id` bigint DEFAULT NULL COMMENT '审核人ID',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `review_comment` text COMMENT '审核意见',
  `is_valid` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_gen_project` (`project_id`),
  KEY `idx_gen_status` (`generate_status`),
  KEY `idx_gen_review` (`review_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件生成任务表';
```

### 2.5 bid_cost_detail（成本明细表）

```sql
CREATE TABLE `bid_cost_detail` (
  `id` bigint NOT NULL COMMENT '主键ID（雪花算法）',
  `project_id` bigint NOT NULL COMMENT '关联项目ID',
  `cost_category` varchar(50) NOT NULL COMMENT '成本类别（labor/material/equipment/subcontract/management/other）',
  `cost_item` varchar(200) NOT NULL COMMENT '成本项名称',
  `planned_amount` decimal(12,2) DEFAULT '0.00' COMMENT '计划金额（万元）',
  `actual_amount` decimal(12,2) DEFAULT '0.00' COMMENT '实际金额（万元）',
  `deviation` decimal(12,2) DEFAULT '0.00' COMMENT '偏差金额（万元）',
  `deviation_rate` decimal(5,2) DEFAULT '0.00' COMMENT '偏差率（%）',
  `remark` text COMMENT '备注',
  `is_valid` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_cost_project` (`project_id`),
  KEY `idx_cost_category` (`cost_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成本明细表';
```

## 三、初始化数据

无需预置初始化数据，所有表数据由业务操作动态产生。
