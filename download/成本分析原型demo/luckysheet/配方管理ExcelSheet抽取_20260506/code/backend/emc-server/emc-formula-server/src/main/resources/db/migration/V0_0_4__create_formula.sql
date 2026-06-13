-- 配方基础信息表
CREATE TABLE IF NOT EXISTS `emc_formula`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_name`    VARCHAR(200) NOT NULL COMMENT '配方名称',
    `formula_code`    VARCHAR(100) NOT NULL DEFAULT '' COMMENT '配方型号',
    `formula_version` VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '配方版本号',
    `base_formula_id` BIGINT       NOT NULL DEFAULT 0 COMMENT '基础配方ID，用于配方迭代',
    `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-发布，2-禁用',
    `json`            LONGTEXT COMMENT '其他信息(JSON格式)',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`         TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='配方基础信息表';

-- 配方配比表
CREATE TABLE IF NOT EXISTS `emc_formula_proportion`
(
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_id`  BIGINT        NOT NULL COMMENT '配方ID，关联formula表',
    `material_id` BIGINT        NOT NULL COMMENT '原料ID，关联material表',
    `proportion`  DECIMAL(8, 4) NOT NULL DEFAULT 0 COMMENT '配比比例（百分比）',
    `remark`      VARCHAR(500)  NOT NULL DEFAULT '' COMMENT '备注',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`   BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`     TINYINT       NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='配方配比表';