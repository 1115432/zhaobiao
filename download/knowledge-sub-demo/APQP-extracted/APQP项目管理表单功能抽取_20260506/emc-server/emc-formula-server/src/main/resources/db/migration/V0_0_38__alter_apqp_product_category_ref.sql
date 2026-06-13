-- ============================================================
-- 产品分类管理 - 修复关联表缺失字段
-- TASK-003: 产品分类管理-后端测试用例
-- 创建时间: 2025-12-30
-- 说明：为关联表添加update_by和update_time字段，并修改create_time默认值
-- 数据库：emc_formula
-- ============================================================

-- 1) 为关联表添加缺失的 update_by 和 update_time 字段
-- 注意：如果字段已存在会报错，需确保首次执行
ALTER TABLE `apqp_product_category_project_category_ref`
    ADD COLUMN `update_by` BIGINT DEFAULT 0 COMMENT '更新人' AFTER `create_by`,
    ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `update_by`;

-- 2) 修改产品分类表的 create_time 默认值（允许默认值）
ALTER TABLE `apqp_product_category`
    MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
