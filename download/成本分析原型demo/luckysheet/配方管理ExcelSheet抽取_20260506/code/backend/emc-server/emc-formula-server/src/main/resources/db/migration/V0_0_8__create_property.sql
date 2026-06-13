-- 属性表
CREATE TABLE IF NOT EXISTS `emc_property`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `property_name` VARCHAR(200) NOT NULL COMMENT '属性名称',
    `property_type` TINYINT      NOT NULL DEFAULT 1 COMMENT '属性类型：1-数值，2-单行文本',
    `use_type` TINYINT      NOT NULL DEFAULT 1 COMMENT '使用类型：1-通用属性，2-原料类型，3-中间体类型',
    `unit`          VARCHAR(100)  NOT NULL DEFAULT '' COMMENT '单位',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY             `idx_property_name` (`deleted`, `property_name`),
    KEY             `idx_property_type` (`deleted`, `property_type`)
) COMMENT ='属性表';

-- 属性使用记录关联表
CREATE TABLE IF NOT EXISTS `emc_property_usage`
(
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `property_id` BIGINT   NOT NULL COMMENT '属性ID，关联property表',
    `data_id`     BIGINT   NOT NULL COMMENT '数据ID，关联具体业务数据',
    `use_type`    TINYINT  NOT NULL COMMENT '使用类型：1-通用属性，2-原料类型，3-中间体类型',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT   NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`   BIGINT   NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`     TINYINT  NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY           `idx_property_id` (`deleted`, `property_id`),
    KEY           `idx_data_id_use_type` (`deleted`, `data_id`, `use_type`),
    KEY           `idx_use_type` (`deleted`, `use_type`)
) COMMENT ='属性使用记录关联表';


-- 删除不需要的字段
ALTER TABLE `emc_material_category` DROP COLUMN `status`;
ALTER TABLE `emc_material_category` DROP COLUMN `category_code`;

-- 新增粒度数据字段
ALTER TABLE `emc_material_category` ADD COLUMN `enable_granularity_data` TINYINT NOT NULL DEFAULT 0 COMMENT '粒度数据开关：0-关闭，1-开启';