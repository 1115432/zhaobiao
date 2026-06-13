CREATE TABLE IF NOT EXISTS `apqp_project_form_snapshot` (
  `id` BIGINT(20) NOT NULL COMMENT '主键ID',
  `project_form_id` BIGINT(20) NOT NULL COMMENT '表单实例ID',
  `revision` INT NOT NULL DEFAULT 1 COMMENT '修订版本',
  `page_key` VARCHAR(128) NOT NULL COMMENT '页面标识',
  `template_version` VARCHAR(32) DEFAULT NULL COMMENT '模板版本',
  `form_content` LONGTEXT NOT NULL COMMENT '标准化表单快照内容',
  `snapshot_type` VARCHAR(32) NOT NULL COMMENT '快照类型：SAVE/SUBMIT/REVIEW/ARCHIVE',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_apqp_form_snapshot_form_revision` (`project_form_id`, `revision`),
  KEY `idx_apqp_form_snapshot_form_type` (`project_form_id`, `snapshot_type`),
  KEY `idx_apqp_form_snapshot_page_key` (`page_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='APQP表单快照表';
