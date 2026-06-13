-- 配方型号表
CREATE TABLE IF NOT EXISTS `emc_formula_model`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `model_code`  VARCHAR(50) NOT NULL COMMENT '配方型号编码（唯一）',
    `model_name`  VARCHAR(50) NOT NULL DEFAULT '' COMMENT '配方型号名称',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    `update_by`   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_model_code` (`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT ='配方型号表';

-- 修改配方表，添加配方型号ID字段
ALTER TABLE `emc_formula`
    ADD COLUMN `formula_model_id` BIGINT NOT NULL DEFAULT 0 COMMENT '配方型号ID，关联emc_formula_model表' AFTER `formula_code`;

-- 数据迁移：将现有formula_code数据迁移到配方型号表
INSERT INTO `emc_formula_model` (`model_code`, `model_name`, `create_by`, `create_time`)
SELECT DISTINCT 
    `formula_code` AS `model_code`,
    `formula_code` AS `model_name`,
    `create_by`,
    MIN(`create_time`) AS `create_time`
FROM `emc_formula`
WHERE `formula_code` IS NOT NULL 
  AND `formula_code` != ''
  AND `deleted` = 0
GROUP BY `formula_code`, `create_by`
ON DUPLICATE KEY UPDATE `model_name` = VALUES(`model_name`);

-- 更新配方表的formula_model_id字段
UPDATE `emc_formula` f
INNER JOIN `emc_formula_model` fm ON f.`formula_code` = fm.`model_code` AND f.`deleted` = 0 AND fm.`deleted` = 0
SET f.`formula_model_id` = fm.`id`
WHERE f.`formula_model_id` = 0;

-- 扩展配方状态：0-草稿，1-发布（锁定），2-禁用
-- status字段已存在，无需修改，只需在代码中使用1表示锁定状态

