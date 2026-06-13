-- 添加成本字段
ALTER TABLE `emc_material`
    ADD COLUMN `cost` decimal(20, 4) NOT NULL DEFAULT '0.00' COMMENT '成本' AFTER `supplier`;

-- 删除批号字段
ALTER TABLE `emc_material`
DROP
COLUMN `batch_no`;