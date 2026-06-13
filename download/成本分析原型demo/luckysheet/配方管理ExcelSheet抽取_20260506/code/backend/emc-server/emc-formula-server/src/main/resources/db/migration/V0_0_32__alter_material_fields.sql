-- 修改原材料字段属性
-- 1. material_name允许为空，修改注释为"原材料名称"
-- 2. material_code非空必填，修改注释为"原材料代码"
-- 3. cost字段修改注释为"原材料价格"

ALTER TABLE emc_material MODIFY COLUMN material_name varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '' COMMENT '原材料名称';

ALTER TABLE emc_material MODIFY COLUMN material_code varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '原材料代码';

ALTER TABLE emc_material MODIFY COLUMN cost decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '原材料价格';
