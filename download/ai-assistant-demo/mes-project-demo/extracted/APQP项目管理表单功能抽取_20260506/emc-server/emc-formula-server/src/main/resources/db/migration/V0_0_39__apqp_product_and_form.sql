-- ============================================================
-- [详细设计] 产品与表单 - 数据库DDL（升级脚本）
-- 数据库：emc_formula
-- 需求ID：264578352109719552
-- TASK-001: 产品与表单-数据库设计
-- 创建时间: 2026-01-05
-- 说明：不创建外键约束，仅通过逻辑字段关联；所有字段必须包含中文含义注释
-- ============================================================

-- 1. 产品分类：无变更（默认按创建时间倒序）

-- 2. 修改：项目分类主数据表（补充启停能力；不使用排序字段，默认按创建时间倒序）
ALTER TABLE `apqp_project_category`
  ADD COLUMN `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '启用状态（1-启用，0-停用）' AFTER `category_name`;

-- 3. 修改：APQP项目表（由占位表扩展为项目主表）
ALTER TABLE `apqp_project`
  ADD COLUMN `project_name` VARCHAR(200) DEFAULT NULL COMMENT '项目名称' AFTER `product_category_id`,
  ADD COLUMN `project_code` VARCHAR(100) DEFAULT NULL COMMENT '项目编号（未删除范围内唯一）' AFTER `project_name`,
  ADD COLUMN `customer_id` BIGINT(20) DEFAULT NULL COMMENT '客户ID（逻辑关联 apqp_customer.id）' AFTER `project_code`,
  ADD COLUMN `product_model` VARCHAR(100) DEFAULT NULL COMMENT '产品型号' AFTER `customer_id`,
  ADD COLUMN `material_code` VARCHAR(100) DEFAULT NULL COMMENT '物料号' AFTER `product_model`,
  ADD COLUMN `plan_start_date` DATE DEFAULT NULL COMMENT '计划开始日期' AFTER `material_code`,
  ADD COLUMN `plan_end_date` DATE DEFAULT NULL COMMENT '计划结束日期' AFTER `plan_start_date`,
  ADD COLUMN `status` VARCHAR(50) DEFAULT NULL COMMENT '项目状态' AFTER `plan_end_date`,
  ADD COLUMN `current_stage_name` VARCHAR(100) DEFAULT NULL COMMENT '当前阶段名称' AFTER `status`,
  ADD COLUMN `current_stage_deadline` DATE DEFAULT NULL COMMENT '当前阶段截止日期' AFTER `current_stage_name`,
  ADD COLUMN `owner_id` BIGINT(20) DEFAULT NULL COMMENT '项目负责人ID（逻辑关联 sys_user.id）' AFTER `current_stage_deadline`,
  ADD COLUMN `owner_name` VARCHAR(50) DEFAULT NULL COMMENT '项目负责人姓名' AFTER `owner_id`;

CREATE UNIQUE INDEX `uk_apqp_project_code_deleted` ON `apqp_project` (`project_code`, `deleted`);
CREATE INDEX `idx_apqp_project_customer_id_deleted` ON `apqp_project` (`customer_id`, `deleted`);
CREATE INDEX `idx_apqp_project_owner_id_deleted` ON `apqp_project` (`owner_id`, `deleted`);

-- 4. 新增：阶段主数据表
CREATE TABLE IF NOT EXISTS `apqp_stage_tpl` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称',
  `stage_order` INT NOT NULL DEFAULT 0 COMMENT '阶段排序（数值越小越靠前）',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '阶段描述',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '启用状态（1-启用，0-停用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stage_name_deleted` (`stage_name`, `deleted`),
  KEY `idx_stage_order_enabled_deleted` (`stage_order`, `enabled`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP阶段主数据表';

-- 5. 新增：表单模板表
CREATE TABLE IF NOT EXISTS `apqp_form_tpl` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `form_name` VARCHAR(200) NOT NULL COMMENT '表单名称',
  `file_code` VARCHAR(100) NOT NULL COMMENT '文件编号（稳定标识）',
  `tpl_version` VARCHAR(50) DEFAULT NULL COMMENT '模板版本',
  `page_key` VARCHAR(100) NOT NULL COMMENT '页面标识（静态表单路由键，全局唯一）',
  `template_uuid` VARCHAR(200) DEFAULT NULL COMMENT '模板文件UUID/路径（逻辑定位）',
  `sheet_name` VARCHAR(200) DEFAULT NULL COMMENT '来源sheet名',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '启用状态（1-启用，0-停用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_code_deleted` (`file_code`, `deleted`),
  UNIQUE KEY `uk_page_key_deleted` (`page_key`, `deleted`),
  KEY `idx_enabled_update_time` (`enabled`, `update_time`),
  KEY `idx_deleted_update_time` (`deleted`, `update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP表单模板表';

-- 6. 新增：阶段-表单-分类矩阵表
CREATE TABLE IF NOT EXISTS `apqp_stage_form_matrix` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `product_category_id` BIGINT(20) NOT NULL COMMENT '产品分类ID（逻辑关联 apqp_product_category.id）',
  `stage_tpl_id` BIGINT(20) NOT NULL COMMENT '阶段模板ID（逻辑关联 apqp_stage_tpl.id）',
  `form_tpl_id` BIGINT(20) NOT NULL COMMENT '表单模板ID（逻辑关联 apqp_form_tpl.id）',
  `applicable` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否适用（1-适用，0-不适用）',
  `required` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否必填（1-必填，0-非必填）',
  `default_role` VARCHAR(100) DEFAULT NULL COMMENT '默认责任角色',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pc_stage_form_deleted` (`product_category_id`, `stage_tpl_id`, `form_tpl_id`, `deleted`),
  KEY `idx_pc_id_deleted` (`product_category_id`, `deleted`),
  KEY `idx_stage_id_deleted` (`stage_tpl_id`, `deleted`),
  KEY `idx_form_id_deleted` (`form_tpl_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP阶段-表单-分类矩阵表';

-- 7. 新增：表单批注/注意事项表
CREATE TABLE IF NOT EXISTS `apqp_form_annotation` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `form_tpl_id` BIGINT(20) NOT NULL COMMENT '表单模板ID（逻辑关联 apqp_form_tpl.id）',
  `anchor_key` VARCHAR(200) DEFAULT NULL COMMENT '锚点Key（字段/区域定位）',
  `content` TEXT NOT NULL COMMENT '批注内容',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序（数值越小越靠前）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_form_tpl_id_deleted` (`form_tpl_id`, `deleted`),
  KEY `idx_form_tpl_sort_deleted` (`form_tpl_id`, `sort_order`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP表单批注/注意事项表';

-- 8. 新增：受控编号规则表
CREATE TABLE IF NOT EXISTS `apqp_doc_number_rule` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `rule_expr` VARCHAR(500) NOT NULL COMMENT '规则表达式',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '启用状态（1-启用，0-停用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_name_deleted` (`rule_name`, `deleted`),
  KEY `idx_enabled_deleted_update_time` (`enabled`, `deleted`, `update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP受控编号规则表';

-- 9. 新增：项目阶段实例表
CREATE TABLE IF NOT EXISTS `apqp_project_stage` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `project_id` BIGINT(20) NOT NULL COMMENT '项目ID（逻辑关联 apqp_project.id）',
  `stage_tpl_id` BIGINT(20) NOT NULL COMMENT '阶段模板ID（逻辑关联 apqp_stage_tpl.id）',
  `stage_name` VARCHAR(100) NOT NULL COMMENT '阶段名称快照',
  `stage_order` INT NOT NULL DEFAULT 0 COMMENT '阶段排序快照',
  `status` VARCHAR(50) NOT NULL COMMENT '阶段状态（未开始/进行中/已完成）',
  `plan_end_date` DATE DEFAULT NULL COMMENT '计划结束日期',
  `actual_end_date` DATE DEFAULT NULL COMMENT '实际结束日期',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_project_id_deleted` (`project_id`, `deleted`),
  KEY `idx_project_stage_order_deleted` (`project_id`, `stage_order`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP项目阶段实例表';

-- 10. 新增：项目表单实例表
CREATE TABLE IF NOT EXISTS `apqp_project_form` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `project_id` BIGINT(20) NOT NULL COMMENT '项目ID（逻辑关联 apqp_project.id）',
  `project_stage_id` BIGINT(20) NOT NULL COMMENT '项目阶段实例ID（逻辑关联 apqp_project_stage.id）',
  `form_tpl_id` BIGINT(20) NOT NULL COMMENT '表单模板ID（逻辑关联 apqp_form_tpl.id）',
  `form_name` VARCHAR(200) NOT NULL COMMENT '表单名称快照',
  `file_code` VARCHAR(100) NOT NULL COMMENT '文件编号快照',
  `page_key` VARCHAR(100) NOT NULL COMMENT '页面标识快照',
  `status` VARCHAR(50) NOT NULL COMMENT '表单状态（草稿/待评审/已通过/已驳回/已归档）',
  `revision` INT NOT NULL DEFAULT 1 COMMENT '修订版本（从1开始）',
  `doc_number` VARCHAR(200) DEFAULT NULL COMMENT '展示编号/受控编号',
  `owner_id` BIGINT(20) DEFAULT NULL COMMENT '表单责任人ID（逻辑关联 sys_user.id）',
  `owner_name` VARCHAR(50) DEFAULT NULL COMMENT '表单责任人姓名',
  `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
  `archived_time` DATETIME DEFAULT NULL COMMENT '归档时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_project_id_deleted` (`project_id`, `deleted`),
  KEY `idx_stage_id_deleted` (`project_stage_id`, `deleted`),
  KEY `idx_form_tpl_id_deleted` (`form_tpl_id`, `deleted`),
  KEY `idx_status_deleted` (`status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP项目表单实例表';

-- 11. 新增：评审任务表
CREATE TABLE IF NOT EXISTS `apqp_review_task` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `project_form_id` BIGINT(20) NOT NULL COMMENT '项目表单实例ID（逻辑关联 apqp_project_form.id）',
  `revision` INT NOT NULL COMMENT '修订版本',
  `status` VARCHAR(50) NOT NULL COMMENT '评审状态（待评审/通过/驳回）',
  `reviewer_id` BIGINT(20) DEFAULT NULL COMMENT '评审人ID（逻辑关联 sys_user.id）',
  `reviewer_name` VARCHAR(50) DEFAULT NULL COMMENT '评审人姓名',
  `conclusion` VARCHAR(50) DEFAULT NULL COMMENT '评审结论',
  `opinion` TEXT DEFAULT NULL COMMENT '评审意见',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_project_form_id_deleted` (`project_form_id`, `deleted`),
  KEY `idx_status_deleted` (`status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP评审任务表';

-- 12. 新增：延期记录表
CREATE TABLE IF NOT EXISTS `apqp_delay_record` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `biz_type` VARCHAR(50) NOT NULL COMMENT '业务类型（STAGE/FORM）',
  `biz_id` BIGINT(20) NOT NULL COMMENT '业务ID（按biz_type逻辑关联 apqp_project_stage.id 或 apqp_project_form.id）',
  `plan_end_date` DATE DEFAULT NULL COMMENT '原计划完成日期',
  `delay_reason` TEXT NOT NULL COMMENT '延期原因',
  `approve_status` VARCHAR(50) NOT NULL COMMENT '审批状态（待审批/通过/驳回）',
  `applicant_id` BIGINT(20) DEFAULT NULL COMMENT '申请人ID（逻辑关联 sys_user.id）',
  `applicant_name` VARCHAR(50) DEFAULT NULL COMMENT '申请人姓名',
  `approver_id` BIGINT(20) DEFAULT NULL COMMENT '审批人ID（逻辑关联 sys_user.id）',
  `approver_name` VARCHAR(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` DATETIME DEFAULT NULL COMMENT '审批时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_biz_type_biz_id_deleted` (`biz_type`, `biz_id`, `deleted`),
  KEY `idx_approve_status_deleted` (`approve_status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP延期记录表';

-- 13. 新增：附件表（业务关联记录）
CREATE TABLE IF NOT EXISTS `apqp_attachment` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `biz_type` VARCHAR(50) NOT NULL COMMENT '业务类型（PROJECT/FORM/REVIEW/DELAY）',
  `biz_id` BIGINT(20) NOT NULL COMMENT '业务ID（按biz_type逻辑关联项目/表单/评审/延期）',
  `file_uuid` VARCHAR(200) NOT NULL COMMENT '文件UUID（由文件服务返回）',
  `file_name` VARCHAR(200) NOT NULL COMMENT '文件名称',
  `file_size` BIGINT(20) DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
  `uploader_id` BIGINT(20) DEFAULT NULL COMMENT '上传人ID（逻辑关联 sys_user.id）',
  `uploader_name` VARCHAR(50) DEFAULT NULL COMMENT '上传人姓名',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_biz_type_biz_id_deleted` (`biz_type`, `biz_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP附件关联表';

-- 14. 新增：静态表单数据表（示例：市场调研报告）
CREATE TABLE IF NOT EXISTS `apqp_form_market_research` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
  `project_form_id` BIGINT(20) NOT NULL COMMENT '项目表单实例ID（逻辑关联 apqp_project_form.id）',
  `revision` INT NOT NULL COMMENT '修订版本',
  `market_background` TEXT DEFAULT NULL COMMENT '市场背景',
  `customer_needs` TEXT DEFAULT NULL COMMENT '客户需求',
  `competitor_analysis` TEXT DEFAULT NULL COMMENT '竞品分析',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_form_revision_deleted` (`project_form_id`, `revision`, `deleted`),
  KEY `idx_project_form_id_deleted` (`project_form_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP静态表单数据表（示例：市场调研报告）';
