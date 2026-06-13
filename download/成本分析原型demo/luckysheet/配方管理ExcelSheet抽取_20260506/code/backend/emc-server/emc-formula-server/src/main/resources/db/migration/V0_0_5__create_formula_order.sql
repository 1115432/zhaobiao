-- 配方生产任务表
CREATE TABLE IF NOT EXISTS `emc_formula_order`
(
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `formula_id`            BIGINT       NOT NULL COMMENT '配方ID，关联formula表',
    `batch_no`              VARCHAR(100) NOT NULL COMMENT '批号',
    `max_particle_size`     VARCHAR(20)  NOT NULL COMMENT '最大颗粒度：>75um/75um/55um/45um/35um/20um/12um/<12um',
    `issuer_id`             BIGINT       NOT NULL COMMENT '发单人ID',
    `ball_mill_material_code` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '球磨料编码',
    `ball_mill_batch_no`    VARCHAR(100) NOT NULL DEFAULT '' COMMENT '球磨单批号',
    `production_line`       VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '生产产线：63线/75线/92线',
    `json`                  LONGTEXT COMMENT '其他信息(JSON格式)',
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    `update_by`             BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`               TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_formula_id` (`formula_id`),
    INDEX `idx_batch_no` (`batch_no`),
    INDEX `idx_issuer_id` (`issuer_id`),
    INDEX `idx_create_by` (`create_by`)
) COMMENT ='配方生产任务表';