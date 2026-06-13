-- 配方管理 Excel Sheet 功能核心 DDL
-- 说明：此文件为抽取包使用的汇总版 DDL，按当前实体和迁移文件整理。
-- 真实工程仍以 emc-formula-server/src/main/resources/db/migration 下的 Flyway 脚本为准。

CREATE TABLE IF NOT EXISTS `emc_formula_model` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `model_code` VARCHAR(50) NOT NULL COMMENT '配方型号编码',
    `model_name` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '配方型号名称',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_model_code` (`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='配方型号表';

CREATE TABLE IF NOT EXISTS `emc_formula` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_name` VARCHAR(200) NOT NULL COMMENT '配方名称',
    `formula_code` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '配方型号',
    `formula_model_id` BIGINT NOT NULL DEFAULT 0 COMMENT '配方型号ID',
    `formula_version` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '配方版本号',
    `base_formula_id` BIGINT NOT NULL DEFAULT 0 COMMENT '基础配方ID，用于配方迭代',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-发布/锁定，2-禁用',
    `json` LONGTEXT COMMENT '扩展信息JSON：psd、description、formulaRemark等',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_formula_model_id` (`formula_model_id`),
    KEY `idx_base_formula_id` (`base_formula_id`),
    KEY `idx_create_by` (`create_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='配方基础信息表';

CREATE TABLE IF NOT EXISTS `emc_formula_proportion` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_id` BIGINT NOT NULL COMMENT '配方ID',
    `material_id` BIGINT NOT NULL COMMENT '原料ID',
    `proportion` DECIMAL(8,4) NOT NULL DEFAULT 0 COMMENT '配比比例',
    `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_formula_id` (`formula_id`),
    KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='配方配比表';

CREATE TABLE IF NOT EXISTS `emc_material_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `category_code` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '分类编码',
    `enable_granularity_data` TINYINT NOT NULL DEFAULT 0 COMMENT '粒度数据开关：0-关闭，1-开启',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='原料分类表';

CREATE TABLE IF NOT EXISTS `emc_material` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_name` VARCHAR(200) DEFAULT '' COMMENT '原材料名称',
    `material_code` VARCHAR(100) NOT NULL COMMENT '原材料代码',
    `material_type` TINYINT NOT NULL DEFAULT 0 COMMENT '原料类型：1-原材料，2-中间体',
    `cost` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '原材料价格',
    `bh` TINYINT NOT NULL DEFAULT 0 COMMENT 'B/H：1-球磨，2-液体，3-固体',
    `category_id` BIGINT NOT NULL DEFAULT 0 COMMENT '分类ID',
    `supplier` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '供应商',
    `remark` VARCHAR(300) DEFAULT '' COMMENT '备注',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-启用，2-禁用',
    `json` LONGTEXT COMMENT '扩展信息JSON：性能属性、粒度数据等',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_material_code` (`material_code`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_material_type` (`material_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='原料基础信息表';

CREATE TABLE IF NOT EXISTS `emc_material_proportion` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `intermediate_id` BIGINT NOT NULL COMMENT '中间体ID',
    `material_id` BIGINT NOT NULL COMMENT '组成原料ID',
    `proportion` DECIMAL(8,4) NOT NULL DEFAULT 0 COMMENT '配比比例',
    `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_intermediate_id` (`intermediate_id`),
    KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='中间体组成配比表';

CREATE TABLE IF NOT EXISTS `emc_material_replace` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_code_id` BIGINT NOT NULL COMMENT '原材料编码ID',
    `material_replace_code_id` BIGINT NOT NULL COMMENT '替换材料编码ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_material_code_id` (`material_code_id`),
    KEY `idx_replace_code_id` (`material_replace_code_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料替换关系表';

CREATE TABLE IF NOT EXISTS `emc_formula_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_id` BIGINT NOT NULL COMMENT '配方ID',
    `batch_no` VARCHAR(100) NOT NULL COMMENT '批号',
    `max_particle_size` VARCHAR(20) NOT NULL COMMENT '最大颗粒度',
    `issuer_id` BIGINT NOT NULL COMMENT '发单人ID',
    `ball_mill_material_code` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '球磨料编码',
    `ball_mill_batch_no` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '球磨单批号',
    `production_line` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '生产产线',
    `is_test_material` TINYINT(1) DEFAULT 0 COMMENT '是否试验料：0-批量，1-试验料',
    `status` TINYINT NOT NULL DEFAULT 5 COMMENT '状态',
    `json` LONGTEXT COMMENT '下单工艺参数、原料清单、设备配置JSON',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_formula_id` (`formula_id`),
    KEY `idx_batch_no` (`batch_no`),
    KEY `idx_issuer_id` (`issuer_id`),
    KEY `idx_status_update_time` (`status`, `update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='配方检查下单表';

CREATE TABLE IF NOT EXISTS `emc_property` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `property_name` VARCHAR(200) NOT NULL COMMENT '属性名称',
    `property_type` TINYINT NOT NULL DEFAULT 1 COMMENT '属性类型：1-数值，2-单行文本',
    `use_type` TINYINT NOT NULL DEFAULT 1 COMMENT '使用类型：1-通用，2-原料类型，3-中间体类型',
    `unit` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '单位',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_property_name` (`deleted`, `property_name`),
    KEY `idx_property_type` (`deleted`, `property_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='属性定义表';

CREATE TABLE IF NOT EXISTS `emc_property_usage` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `property_id` BIGINT NOT NULL COMMENT '属性ID',
    `data_id` BIGINT NOT NULL COMMENT '业务数据ID',
    `use_type` TINYINT NOT NULL COMMENT '使用类型',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_property_id` (`deleted`, `property_id`),
    KEY `idx_data_id_use_type` (`deleted`, `data_id`, `use_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='属性使用记录表';

CREATE TABLE IF NOT EXISTS `emc_ball_mill_material` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_code` VARCHAR(100) NOT NULL COMMENT '球磨料编码',
    `first_production_time` DATETIME NOT NULL COMMENT '首次生产时间',
    `total_production` DECIMAL(15,3) NOT NULL DEFAULT 0.000 COMMENT '累计生产总量kg',
    `raw_materials_md5` VARCHAR(32) NOT NULL COMMENT '原料信息MD5',
    `json` LONGTEXT NOT NULL COMMENT '原料信息JSON',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_material_code` (`material_code`),
    KEY `idx_raw_materials_md5` (`raw_materials_md5`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='球磨料表';

CREATE TABLE IF NOT EXISTS `emc_ball_mill_material_relation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `ball_mill_material_id` BIGINT NOT NULL COMMENT '球磨料ID',
    `formula_id` BIGINT NOT NULL COMMENT '应用配方ID',
    `batch_no` VARCHAR(100) NOT NULL COMMENT '批号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by` BIGINT NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_ball_mill_material_id` (`ball_mill_material_id`),
    KEY `idx_formula_id` (`formula_id`),
    KEY `idx_batch_no` (`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='球磨料关联表';
