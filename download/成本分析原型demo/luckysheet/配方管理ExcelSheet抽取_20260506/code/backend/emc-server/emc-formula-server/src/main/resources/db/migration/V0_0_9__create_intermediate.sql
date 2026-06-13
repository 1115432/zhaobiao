-- 中间体分类表
CREATE TABLE IF NOT EXISTS `emc_intermediate_category`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='中间体分类表';


-- 通用配置表
CREATE TABLE IF NOT EXISTS `emc_system_config`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(255) NOT NULL COMMENT '配置名',
    `json`                  LONGTEXT COMMENT '配置值（JSON格式）',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT ='通用配置表';
