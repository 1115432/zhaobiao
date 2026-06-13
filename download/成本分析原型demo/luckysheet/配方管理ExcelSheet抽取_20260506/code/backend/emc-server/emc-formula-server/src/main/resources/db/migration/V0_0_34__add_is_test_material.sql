-- 配方单和中间体单添加任务类型字段（试验料/批料）
-- 用于区分用户下单时选择的任务类型

-- 配方单表添加is_test_material字段（如果不存在）
ALTER TABLE `emc_formula_order`
    ADD COLUMN `is_test_material` TINYINT(1) DEFAULT 0 COMMENT '是否试验料：0-批量，1-试验料' AFTER `production_line`;

-- 中间体单表添加is_test_material字段（如果不存在）
ALTER TABLE `emc_intermediate_order`
    ADD COLUMN `is_test_material` TINYINT(1) DEFAULT 0 COMMENT '是否试验料：0-批量，1-试验料' AFTER `material_id`;
