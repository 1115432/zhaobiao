-- 投标项目信息表
CREATE TABLE `bid_project` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `doc_id`        BIGINT       NOT NULL                COMMENT '文档ID',
  `project_name`  VARCHAR(500) DEFAULT NULL            COMMENT '项目名称',
  `budget`        VARCHAR(200) DEFAULT NULL            COMMENT '采购预算',
  `purchaser`     VARCHAR(200) DEFAULT NULL            COMMENT '采购单位',
  `agent`         VARCHAR(200) DEFAULT NULL            COMMENT '采购代理机构',
  `deadline`      VARCHAR(200) DEFAULT NULL            COMMENT '磋商截止时间',
  `deposit`       VARCHAR(500) DEFAULT NULL            COMMENT '磋商保证金',
  `qualification` TEXT         DEFAULT NULL            COMMENT '供应商资格要求',
  `service_period` VARCHAR(500) DEFAULT NULL           COMMENT '服务期限',
  `eval_method`   VARCHAR(200) DEFAULT NULL            COMMENT '评审办法',
  `ext_data`      JSON         DEFAULT NULL            COMMENT '扩展字段(放不下的信息)',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标项目信息表';

-- 投标包信息表
CREATE TABLE `bid_package` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '包ID',
  `project_id`      BIGINT       NOT NULL                COMMENT '项目ID',
  `package_name`    VARCHAR(200) NOT NULL                COMMENT '包名称(如:包一)',
  `package_budget`  VARCHAR(200) DEFAULT NULL            COMMENT '包预算金额',
  `service_content` TEXT         DEFAULT NULL            COMMENT '服务内容摘要',
  `ext_data`        JSON         DEFAULT NULL            COMMENT '扩展字段(商务/技术等详情)',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标包信息表';
