-- 原料分类表
CREATE TABLE IF NOT EXISTS `emc_material_category`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `category_code` VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '分类编码',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-启用，2-禁用',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='原料分类表';

-- 原料基础信息表
CREATE TABLE IF NOT EXISTS `emc_material`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_name` VARCHAR(200) NOT NULL COMMENT '原料名称',
    `material_code` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '原料编码',
    `material_type` TINYINT      NOT NULL DEFAULT 0 COMMENT '原料类型：1-原材料，2-中间体',
    `batch_no`      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '批号',
    `bh`            TINYINT      NOT NULL DEFAULT 0 COMMENT 'B/H：1-球磨，2-液体，3-固体',
    `category_id`   BIGINT       NOT NULL DEFAULT 0 COMMENT '分类ID，关联material_category表',
    `supplier`      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '供应商',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-启用，2-禁用',
    `json`          LONGTEXT COMMENT '其他信息(JSON格式)',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='原料基础信息表';

-- 原料配比表
CREATE TABLE IF NOT EXISTS `emc_material_proportion`
(
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `intermediate_id` BIGINT         NOT NULL COMMENT '中间体ID，关联material表',
    `material_id`     BIGINT         NOT NULL COMMENT '配方原料ID，关联material表',
    `proportion`      DECIMAL(8, 4)  NOT NULL DEFAULT 0 COMMENT '配比比例（百分比）',
    `remark`          VARCHAR(500)   NOT NULL DEFAULT '' COMMENT '备注',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT         NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`       BIGINT         NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`         TINYINT        NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='原料配比表';
