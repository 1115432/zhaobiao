-- 球磨料管理相关表

-- 球磨料表
CREATE TABLE IF NOT EXISTS `emc_ball_mill_material`
(
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_code`         VARCHAR(100) NOT NULL COMMENT '球磨料编码',
    `first_production_time` DATETIME     NOT NULL COMMENT '首次生产时间',
    `total_production`      DECIMAL(15,3) NOT NULL DEFAULT 0.000 COMMENT '累计生产总量(kg)',
    `raw_materials_md5`     VARCHAR(32)  NOT NULL COMMENT '原料信息MD5，用于快速检索',
    `json`                  LONGTEXT     NOT NULL COMMENT '原料信息JSON（原料ID/原料配比信息）',
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`               TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_material_code` (`material_code`),
    INDEX `idx_first_production_time` (`first_production_time`),
    INDEX `idx_raw_materials_md5` (`raw_materials_md5`),
    INDEX `idx_create_by` (`create_by`)
) COMMENT ='球磨料表';

-- 球磨料关联表
CREATE TABLE IF NOT EXISTS `emc_ball_mill_material_relation`
(
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `ball_mill_material_id` BIGINT       NOT NULL COMMENT '球磨料表关联ID',
    `formula_id`            BIGINT       NOT NULL COMMENT '应用配方ID',
    `batch_no`              VARCHAR(100) NOT NULL COMMENT '批号',
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`               TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_ball_mill_material_id` (`ball_mill_material_id`),
    INDEX `idx_formula_id` (`formula_id`),
    INDEX `idx_batch_no` (`batch_no`),
    INDEX `idx_create_by` (`create_by`),
    FOREIGN KEY (`ball_mill_material_id`) REFERENCES `emc_ball_mill_material` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) COMMENT ='球磨料关联表';