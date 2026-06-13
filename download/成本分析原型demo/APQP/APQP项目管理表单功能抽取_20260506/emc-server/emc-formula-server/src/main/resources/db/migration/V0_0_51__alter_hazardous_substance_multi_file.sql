-- 有害物质管理 - 支持同客户多文件
-- 1. 去掉主表客户唯一约束
-- 2. 履历表新增 substance_id 字段并添加索引
-- 3. 回填已有履历记录的 substance_id

ALTER TABLE `apqp_hazardous_substance` DROP INDEX `uk_customer_id`;

ALTER TABLE `apqp_hazardous_substance_history`
    ADD COLUMN `substance_id` BIGINT(20) DEFAULT NULL COMMENT '关联主表记录ID' AFTER `customer_id`,
    ADD KEY `idx_substance_id` (`substance_id`);

UPDATE `apqp_hazardous_substance_history` h
    INNER JOIN `apqp_hazardous_substance` s ON h.customer_id = s.customer_id AND s.deleted = 0
SET h.substance_id = s.id
WHERE h.deleted = 0 AND h.substance_id IS NULL;
