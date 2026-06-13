-- 修改emc_material表中cost字段的数据类型从decimal(20,4)改为decimal(18,2)
ALTER TABLE `emc_material` MODIFY COLUMN `cost` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '成本';