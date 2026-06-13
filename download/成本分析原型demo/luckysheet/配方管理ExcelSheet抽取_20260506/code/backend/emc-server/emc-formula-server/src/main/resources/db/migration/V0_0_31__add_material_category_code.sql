-- 原料分类表增加code字段
ALTER TABLE `emc_material_category` 
ADD COLUMN `code` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '分类代码' AFTER `category_name`;
