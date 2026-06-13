-- ============================================================
-- Flyway Migration Script: V0_0_53
-- 描述: APQP项目管理-新增产品组字段、关联基础研究项目、初始文件字段及产品组字典数据
-- 涉及表: apqp_project, emc_dictionary
-- ============================================================

-- ------------------------------------------------------------
-- 1. apqp_project 表修改 - 新增3个字段 + 1个索引
-- ------------------------------------------------------------

-- 新增产品组字段（来源于数据字典"产品组"配置项）
ALTER TABLE `apqp_project`
    ADD COLUMN `product_group` VARCHAR(50) DEFAULT NULL COMMENT '产品组（来源于数据字典"产品组"配置项）' AFTER `project_category_id`;

-- 新增关联基础研究项目ID字段（客户类项目可选关联）
ALTER TABLE `apqp_project`
    ADD COLUMN `related_research_project_id` BIGINT DEFAULT NULL COMMENT '关联基础研究项目ID（客户类项目可选关联）' AFTER `product_description`;

-- 新增关联初始文件ID字段
ALTER TABLE `apqp_project`
    ADD COLUMN `initial_file_id` VARCHAR(2000) DEFAULT NULL COMMENT '关联初始文件UUID' AFTER `related_research_project_id`;

-- 新增关联初始文件名称字段
ALTER TABLE `apqp_project`
    ADD COLUMN `initial_file_name` VARCHAR(2000) DEFAULT NULL COMMENT '关联初始文件名称' AFTER `initial_file_id`;

-- 新增项目编号前缀索引（用于编号生成时查询最大序号）
ALTER TABLE `apqp_project`
    ADD INDEX `idx_project_code_prefix` (`project_code`);

-- ------------------------------------------------------------
-- 2. emc_dictionary 新增产品组字典数据
-- ------------------------------------------------------------

-- 新增"产品组"字典项（type=1为字典）
INSERT INTO `emc_dictionary` (`name`, `type`, `parent_id`, `is_built_in`, `create_by`, `update_by`, `deleted`)
SELECT '产品组', 1, 0, 0, 0, 0, 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `emc_dictionary` WHERE `name` = '产品组' AND `type` = 1 AND `deleted` = 0);
