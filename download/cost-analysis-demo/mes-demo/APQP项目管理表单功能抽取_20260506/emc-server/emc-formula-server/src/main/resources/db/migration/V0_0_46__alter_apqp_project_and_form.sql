-- ============================================================
-- Flyway Migration Script: V0_0_46
-- 描述: APQP项目管理-项目列表/新建项目/制定开发计划 数据库变更
-- 涉及表: apqp_project, apqp_project_form
-- ============================================================

-- ------------------------------------------------------------
-- 1. apqp_project 表修改 - 新增2个字段
-- ------------------------------------------------------------

-- 新增产品描述字段
ALTER TABLE `apqp_project` ADD COLUMN `product_description` varchar(500) DEFAULT NULL COMMENT '产品描述' AFTER `owner_name`;

-- 新增创建人姓名字段（冗余存储，避免关联查询）
ALTER TABLE `apqp_project` ADD COLUMN `creator_name` varchar(50) DEFAULT NULL COMMENT '创建人姓名' AFTER `create_by`;

-- ------------------------------------------------------------
-- 2. apqp_project_form 表修改 - 新增6个字段
-- ------------------------------------------------------------

-- 新增责任部门字段
ALTER TABLE `apqp_project_form` ADD COLUMN `department_id` bigint DEFAULT NULL COMMENT '责任部门ID' AFTER `owner_name`;
ALTER TABLE `apqp_project_form` ADD COLUMN `department_name` varchar(100) DEFAULT NULL COMMENT '责任部门名称' AFTER `department_id`;

-- 新增审核人字段
ALTER TABLE `apqp_project_form` ADD COLUMN `reviewer_id` bigint DEFAULT NULL COMMENT '审核人ID' AFTER `department_name`;
ALTER TABLE `apqp_project_form` ADD COLUMN `reviewer_name` varchar(100) DEFAULT NULL COMMENT '审核人姓名' AFTER `reviewer_id`;

-- 新增计划完成时间字段
ALTER TABLE `apqp_project_form` ADD COLUMN `plan_complete_date` date DEFAULT NULL COMMENT '计划完成时间' AFTER `reviewer_name`;

-- 新增内容序号字段（用于制定开发计划表格排序）
ALTER TABLE `apqp_project_form` ADD COLUMN `content_order` int DEFAULT 0 COMMENT '内容序号（阶段内排序）' AFTER `form_name`;
