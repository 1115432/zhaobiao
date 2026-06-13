ALTER TABLE `apqp_customer`
    ADD COLUMN `sales_owner` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '销售负责人' AFTER `code`;

CREATE INDEX `idx_sales_owner` ON `apqp_customer` (`sales_owner`) COMMENT '销售负责人索引';
