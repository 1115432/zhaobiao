-- ============================================================
-- [详细设计] 项目分类与流程配置 - 数据库DDL（升级脚本）
-- 数据库：emc_formula
-- 需求ID：259140215506079744
-- TASK-001: 项目分类与流程配置-数据库设计
-- 创建时间: 2026-01-09
-- 说明：不创建外键约束，仅通过逻辑字段关联；所有字段必须包含中文含义注释
-- ============================================================

-- 1. 创建项目分类阶段配置表
CREATE TABLE `apqp_project_category_stage_config` (
  `id` bigint NOT NULL COMMENT '主键ID，雪花算法生成',
  `project_category_id` bigint NOT NULL COMMENT '项目分类ID（逻辑关联 apqp_project_category.id）',
  `stage_name` varchar(100) NOT NULL COMMENT '阶段名称',
  `stage_order` int NOT NULL DEFAULT '0' COMMENT '阶段排序（数值越小越靠前）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pc_stage_name_deleted` (`project_category_id`, `stage_name`, `deleted`) COMMENT '项目分类下阶段名称唯一索引（未删除范围）',
  KEY `idx_pc_id_order_deleted` (`project_category_id`, `stage_order`, `deleted`) COMMENT '按项目分类和排序查询索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='APQP项目分类阶段配置表';

-- 2. 创建项目分类阶段表单模板关联表
CREATE TABLE `apqp_project_category_stage_form_ref` (
  `id` bigint NOT NULL COMMENT '主键ID，雪花算法生成',
  `stage_config_id` bigint NOT NULL COMMENT '阶段配置ID（逻辑关联 apqp_project_category_stage_config.id）',
  `form_tpl_id` bigint NOT NULL COMMENT '表单模板ID（逻辑关联 apqp_form_tpl.id）',
  `form_order` int NOT NULL DEFAULT '0' COMMENT '表单排序（阶段内排序，数值越小越靠前）',
  `sequence_number` int NOT NULL DEFAULT '0' COMMENT '跨阶段连续序号（项目分类维度从1开始）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标记（0-未删除，1-已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stage_form_deleted` (`stage_config_id`, `form_tpl_id`, `deleted`) COMMENT '阶段内表单模板唯一索引（未删除范围）',
  KEY `idx_stage_id_order_deleted` (`stage_config_id`, `form_order`, `deleted`) COMMENT '按阶段和排序查询索引',
  KEY `idx_form_tpl_id_deleted` (`form_tpl_id`, `deleted`) COMMENT '按表单模板查询索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='APQP项目分类阶段表单模板关联表';

-- 3. 修改项目表，新增项目分类关联字段
ALTER TABLE `apqp_project` 
ADD COLUMN `project_category_id` bigint DEFAULT NULL COMMENT '项目分类ID（逻辑关联 apqp_project_category.id）' AFTER `product_category_id`,
ADD KEY `idx_project_category_id_deleted` (`project_category_id`, `deleted`) COMMENT '用于引用校验统计索引';
