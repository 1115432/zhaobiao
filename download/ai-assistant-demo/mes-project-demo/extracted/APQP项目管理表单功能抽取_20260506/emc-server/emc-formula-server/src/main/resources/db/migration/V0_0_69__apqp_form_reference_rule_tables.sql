-- APQP 表单引用规则关系表（方案 B：SSOT 在表，物化至 apqp_form_tpl_meta.reference_rules_json）

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule` (
  `id`              BIGINT       NOT NULL COMMENT '主键ID',
  `form_tpl_id`     BIGINT       NOT NULL COMMENT '归属模板（与 apqp_form_tpl_meta.form_tpl_id 一致）',
  `rule_id`         VARCHAR(64)  NOT NULL COMMENT '业务唯一，如 mf-standards-summary',
  `rule_type`       VARCHAR(32)  NOT NULL COMMENT 'DERIVED | SHARED_SOURCE',
  `enabled`         TINYINT(1)   NOT NULL DEFAULT 1,
  `priority`        INT          NULL COMMENT '对应 FormReferenceRule.priority',
  `fill_mode`       VARCHAR(32)  NULL COMMENT 'ON_LOAD_READONLY | ON_LOAD_EDITABLE',
  `merge_policy`    VARCHAR(32)  NULL COMMENT 'FIRST_NON_BLANK | CONCAT_TEXT | JSON_DEEP_MERGE 等',
  `merge_options_json` JSON      NULL COMMENT '{separator,prefixLabels}',
  `shared_value_key` VARCHAR(128) NULL COMMENT '仅 SHARED_SOURCE：共享键',
  `source_revision_policy` VARCHAR(64) NULL COMMENT '规则级默认；来源行可覆盖',
  `cardinality`     VARCHAR(32)   NULL,
  `sync_mode`       VARCHAR(32)   NULL,
  `description`     VARCHAR(512)  NULL,
  `target_form_tpl_id` BIGINT    NULL COMMENT 'DERIVED 单目标',
  `target_page_key`    VARCHAR(64) NULL,
  `target_path`        VARCHAR(256) NULL,
  `target_kind`        VARCHAR(32) NULL,
  `revision`        INT          NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `deleted`         TINYINT(1)   NOT NULL DEFAULT 0,
  `create_by`       BIGINT       NULL,
  `create_time`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `update_by`       BIGINT       NULL,
  `update_time`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_tpl_rule` (`form_tpl_id`, `rule_id`, `deleted`),
  KEY `idx_tpl_enabled` (`form_tpl_id`, `enabled`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='APQP 表单引用规则主表';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_source` (
  `id`          BIGINT       NOT NULL,
  `rule_pk`     BIGINT       NOT NULL COMMENT 'apqp_form_reference_rule.id',
  `ordinal`     INT          NOT NULL DEFAULT 0,
  `source_type` VARCHAR(32)  NOT NULL COMMENT 'FORM_FIELD | PRESET | STATIC',
  `form_tpl_id` BIGINT       NULL,
  `page_key`    VARCHAR(64)  NULL,
  `path`        VARCHAR(256) NULL,
  `scope`       VARCHAR(64)  NULL,
  `preset_key`  VARCHAR(128) NULL,
  `static_value_json` JSON   NULL,
  `source_revision_policy` VARCHAR(64) NULL,
  `deleted`     TINYINT(1)   NOT NULL DEFAULT 0,
  `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `update_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_rule_ord` (`rule_pk`, `ordinal`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='引用规则来源';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_target` (
  `id`          BIGINT       NOT NULL,
  `rule_pk`     BIGINT       NOT NULL,
  `ordinal`     INT          NOT NULL DEFAULT 0,
  `form_tpl_id` BIGINT       NOT NULL,
  `page_key`    VARCHAR(64)  NOT NULL,
  `path`        VARCHAR(256) NOT NULL,
  `kind`        VARCHAR(32)  NULL,
  `deleted`     TINYINT(1)   NOT NULL DEFAULT 0,
  `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `update_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_rule_ord` (`rule_pk`, `ordinal`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='SHARED_SOURCE 目标列表';

CREATE TABLE IF NOT EXISTS `apqp_form_reference_rule_audit` (
  `id`           BIGINT       NOT NULL,
  `form_tpl_id`  BIGINT       NOT NULL,
  `action`       VARCHAR(16)  NOT NULL COMMENT 'CREATE|UPDATE|DELETE|MATERIALIZE',
  `rule_id`      VARCHAR(64)  NULL,
  `before_json`  JSON         NULL,
  `after_json`   JSON         NULL,
  `operator_id`  BIGINT       NULL,
  `operate_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_tpl_time` (`form_tpl_id`, `operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='引用规则审计';
