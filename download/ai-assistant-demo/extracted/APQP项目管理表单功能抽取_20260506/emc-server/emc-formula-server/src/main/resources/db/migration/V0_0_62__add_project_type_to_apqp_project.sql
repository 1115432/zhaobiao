-- ============================================================
-- Flyway Migration Script: V0_0_62
-- 描述: APQP项目表新增project_type字段（客户类/基础研究类）
-- 涉及表: apqp_project
-- ============================================================

ALTER TABLE `apqp_project`
    ADD COLUMN `project_type` VARCHAR(20) DEFAULT NULL COMMENT '项目类型（客户类/基础研究类）' AFTER `project_category_id`;

UPDATE `apqp_project`
SET `project_type` = '客户类'
WHERE `project_type` IS NULL
  AND `deleted` = 0;
