-- 材料替换关系表
CREATE TABLE IF NOT EXISTS `emc_material_replace`
(
    `id`                        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `material_code_id`          BIGINT       NOT NULL COMMENT '原材料编码ID',
    `material_replace_code_id`  BIGINT       NOT NULL COMMENT '替换材料编码ID',
    `create_time`               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`                 BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`                 BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`                   TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`)
) COMMENT = '材料替换关系表：管理材料之间的替换关系';