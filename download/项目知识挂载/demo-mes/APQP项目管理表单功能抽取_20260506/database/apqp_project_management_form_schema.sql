-- APQP project management form schema.
-- This standalone DDL is distilled from emc-formula-server Flyway migrations V0_0_35, V0_0_37-V0_0_40, V0_0_42-V0_0_49, V0_0_53, V0_0_62, V0_0_64, V0_0_68 and V0_0_69.

CREATE TABLE IF NOT EXISTS `apqp_customer` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `customer_code` VARCHAR(64) NOT NULL,
  `customer_name` VARCHAR(128) NOT NULL,
  `contact_person` VARCHAR(64) DEFAULT NULL,
  `contact_phone` VARCHAR(64) DEFAULT NULL,
  `sales_owner_id` BIGINT DEFAULT NULL,
  `sales_owner_name` VARCHAR(64) DEFAULT NULL,
  `remark` VARCHAR(512) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_customer_code_deleted` (`customer_code`, `deleted`),
  KEY `idx_apqp_customer_name_deleted` (`customer_name`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP customer master data';

CREATE TABLE IF NOT EXISTS `apqp_product_category` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `category_code` VARCHAR(64) NOT NULL,
  `category_name` VARCHAR(128) NOT NULL,
  `description` VARCHAR(512) DEFAULT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_product_category_code_deleted` (`category_code`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP product category';

CREATE TABLE IF NOT EXISTS `apqp_project_category` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `category_code` VARCHAR(64) NOT NULL,
  `category_name` VARCHAR(128) NOT NULL,
  `category_desc` VARCHAR(512) DEFAULT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_project_category_code_deleted` (`category_code`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project category';

CREATE TABLE IF NOT EXISTS `apqp_product_category_project_category_ref` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `product_category_id` BIGINT NOT NULL,
  `project_category_id` BIGINT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_product_project_category_deleted` (`product_category_id`, `project_category_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP product category to project category relation';

CREATE TABLE IF NOT EXISTS `apqp_project` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_code` VARCHAR(64) NOT NULL,
  `project_name` VARCHAR(256) NOT NULL,
  `product_category_id` BIGINT DEFAULT NULL,
  `project_category_id` BIGINT DEFAULT NULL,
  `project_type` VARCHAR(64) DEFAULT NULL,
  `product_group` VARCHAR(128) DEFAULT NULL,
  `product_model` VARCHAR(128) DEFAULT NULL,
  `customer_id` BIGINT DEFAULT NULL,
  `customer_code` VARCHAR(64) DEFAULT NULL,
  `customer_name` VARCHAR(128) DEFAULT NULL,
  `owner_id` BIGINT DEFAULT NULL,
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `plan_start_date` DATE DEFAULT NULL,
  `plan_end_date` DATE DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
  `product_description` TEXT DEFAULT NULL,
  `related_research_project_id` BIGINT DEFAULT NULL,
  `related_research_project_name` VARCHAR(256) DEFAULT NULL,
  `initial_file_id` VARCHAR(128) DEFAULT NULL,
  `initial_file_name` VARCHAR(256) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_project_code_deleted` (`project_code`, `deleted`),
  KEY `idx_apqp_project_customer_id_deleted` (`customer_id`, `deleted`),
  KEY `idx_apqp_project_category_deleted` (`project_category_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project';

CREATE TABLE IF NOT EXISTS `apqp_stage_tpl` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `stage_name` VARCHAR(128) NOT NULL,
  `stage_order` INT NOT NULL,
  `description` VARCHAR(512) DEFAULT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_stage_tpl_order_deleted` (`stage_order`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP stage template';

CREATE TABLE IF NOT EXISTS `apqp_form_tpl` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `form_name` VARCHAR(256) NOT NULL,
  `file_code` VARCHAR(64) DEFAULT NULL,
  `page_key` VARCHAR(128) DEFAULT NULL,
  `tpl_version` VARCHAR(32) DEFAULT NULL,
  `content_order` INT DEFAULT NULL,
  `description` VARCHAR(512) DEFAULT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_form_tpl_page_key_deleted` (`page_key`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form template';

CREATE TABLE IF NOT EXISTS `apqp_form_tpl_meta` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `form_tpl_id` BIGINT NOT NULL,
  `form_name` VARCHAR(256) NOT NULL,
  `file_code` VARCHAR(64) DEFAULT NULL,
  `tpl_version` VARCHAR(32) DEFAULT NULL,
  `page_key` VARCHAR(128) NOT NULL,
  `meta_json` JSON NOT NULL,
  `reference_rules_json` JSON DEFAULT NULL,
  `retention_years` INT DEFAULT NULL,
  `footer_remark` VARCHAR(512) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_form_tpl_meta_tpl_deleted` (`form_tpl_id`, `deleted`),
  KEY `idx_apqp_form_tpl_meta_page_key` (`page_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form template metadata';

CREATE TABLE IF NOT EXISTS `apqp_project_category_stage_config` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_category_id` BIGINT NOT NULL,
  `stage_tpl_id` BIGINT DEFAULT NULL,
  `stage_name` VARCHAR(128) NOT NULL,
  `stage_order` INT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_project_category_stage_config_category` (`project_category_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project category stage config';

CREATE TABLE IF NOT EXISTS `apqp_project_category_stage_form_ref` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `stage_config_id` BIGINT NOT NULL,
  `form_tpl_id` BIGINT NOT NULL,
  `content_order` INT NOT NULL DEFAULT 0,
  `department_id` BIGINT DEFAULT NULL,
  `department_name` VARCHAR(128) DEFAULT NULL,
  `owner_id` BIGINT DEFAULT NULL,
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `reviewer_id` BIGINT DEFAULT NULL,
  `reviewer_name` VARCHAR(64) DEFAULT NULL,
  `plan_days` INT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_stage_form_ref_deleted` (`stage_config_id`, `form_tpl_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP stage config to form template relation';

CREATE TABLE IF NOT EXISTS `apqp_project_stage` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `stage_tpl_id` BIGINT DEFAULT NULL,
  `stage_name` VARCHAR(128) NOT NULL,
  `stage_order` INT NOT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
  `plan_start_date` DATE DEFAULT NULL,
  `plan_end_date` DATE DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_project_stage_project_order` (`project_id`, `stage_order`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project stage instance';

CREATE TABLE IF NOT EXISTS `apqp_project_form` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_id` BIGINT NOT NULL,
  `project_stage_id` BIGINT NOT NULL,
  `form_tpl_id` BIGINT NOT NULL,
  `form_name` VARCHAR(256) NOT NULL,
  `file_code` VARCHAR(64) DEFAULT NULL,
  `page_key` VARCHAR(128) DEFAULT NULL,
  `status` VARCHAR(32) NOT NULL DEFAULT '草稿',
  `revision` INT NOT NULL DEFAULT 1,
  `doc_number` VARCHAR(128) DEFAULT NULL,
  `form_content` LONGTEXT DEFAULT NULL,
  `content_order` INT DEFAULT NULL,
  `department_id` BIGINT DEFAULT NULL,
  `department_name` VARCHAR(128) DEFAULT NULL,
  `owner_id` BIGINT DEFAULT NULL,
  `owner_name` VARCHAR(64) DEFAULT NULL,
  `reviewer_id` BIGINT DEFAULT NULL,
  `reviewer_name` VARCHAR(64) DEFAULT NULL,
  `plan_complete_date` DATE DEFAULT NULL,
  `submit_time` DATETIME DEFAULT NULL,
  `archived_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_project_form_project_stage` (`project_id`, `project_stage_id`, `deleted`),
  KEY `idx_apqp_project_form_tpl` (`form_tpl_id`, `deleted`),
  KEY `idx_apqp_project_form_page_key` (`page_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project form instance';

CREATE TABLE IF NOT EXISTS `apqp_project_form_snapshot` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_form_id` BIGINT NOT NULL,
  `project_id` BIGINT DEFAULT NULL,
  `form_tpl_id` BIGINT DEFAULT NULL,
  `page_key` VARCHAR(128) DEFAULT NULL,
  `revision` INT NOT NULL,
  `template_version` VARCHAR(64) DEFAULT NULL,
  `form_content` LONGTEXT NOT NULL,
  `snapshot_type` VARCHAR(32) NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_form_snapshot_form_revision` (`project_form_id`, `revision`),
  KEY `idx_apqp_form_snapshot_form_type` (`project_form_id`, `snapshot_type`),
  KEY `idx_apqp_form_snapshot_page_key` (`page_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project form save and submit snapshot';

CREATE TABLE IF NOT EXISTS `apqp_review_task` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `project_form_id` BIGINT NOT NULL,
  `revision` INT NOT NULL DEFAULT 1,
  `status` VARCHAR(32) NOT NULL,
  `reviewer_id` BIGINT DEFAULT NULL,
  `reviewer_name` VARCHAR(64) DEFAULT NULL,
  `review_time` DATETIME DEFAULT NULL,
  `review_comment` VARCHAR(512) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_review_task_form_deleted` (`project_form_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP project form review task';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `form_tpl_id` BIGINT NOT NULL,
  `rule_id` VARCHAR(128) NOT NULL,
  `rule_name` VARCHAR(256) NOT NULL,
  `enabled` TINYINT NOT NULL DEFAULT 1,
  `priority` INT NOT NULL DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY `uk_apqp_ref_rule_tpl_rule_deleted` (`form_tpl_id`, `rule_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form reference rule';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_source` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `rule_pk` BIGINT NOT NULL,
  `source_page_key` VARCHAR(128) NOT NULL,
  `source_field_key` VARCHAR(128) DEFAULT NULL,
  `source_selector_json` JSON DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_ref_rule_source_rule` (`rule_pk`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form reference rule source';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_target` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `rule_pk` BIGINT NOT NULL,
  `target_field_key` VARCHAR(128) NOT NULL,
  `target_sheet_key` VARCHAR(128) DEFAULT NULL,
  `readonly` TINYINT NOT NULL DEFAULT 0,
  `transform_json` JSON DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_ref_rule_target_rule` (`rule_pk`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form reference rule target';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_audit` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `rule_pk` BIGINT NOT NULL,
  `action` VARCHAR(32) NOT NULL,
  `before_json` JSON DEFAULT NULL,
  `after_json` JSON DEFAULT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `operator_name` VARCHAR(64) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_ref_rule_audit_rule` (`rule_pk`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form reference rule audit';

CREATE TABLE IF NOT EXISTS `apqp_form_annotation` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `form_tpl_id` BIGINT NOT NULL,
  `annotation_text` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_form_annotation_tpl` (`form_tpl_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP form annotation';

CREATE TABLE IF NOT EXISTS `apqp_attachment` (
  `id` BIGINT NOT NULL PRIMARY KEY,
  `biz_type` VARCHAR(64) NOT NULL,
  `biz_id` BIGINT NOT NULL,
  `file_uuid` VARCHAR(128) NOT NULL,
  `file_name` VARCHAR(256) NOT NULL,
  `file_size` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT DEFAULT NULL,
  `update_by` BIGINT DEFAULT NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  KEY `idx_apqp_attachment_biz` (`biz_type`, `biz_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP attachment relation';

