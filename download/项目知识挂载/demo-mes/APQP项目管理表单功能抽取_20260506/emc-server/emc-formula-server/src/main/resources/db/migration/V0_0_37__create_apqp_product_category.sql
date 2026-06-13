-- ============================================================
-- 产品分类管理 - 创建产品分类/项目分类/关联/项目占位表
-- TASK-001: 产品分类管理-数据库设计
-- 创建时间: 2025-12-30
-- 说明：不创建外键约束，仅通过逻辑字段关联；所有字段必须包含中文含义注释
-- 数据库：emc_formula
-- ============================================================

-- 1) 产品分类表：存储产品分类主数据
CREATE TABLE IF NOT EXISTS `apqp_product_category` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `category_name` VARCHAR(100) NOT NULL COMMENT '产品分类名称（未删除范围内唯一）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name_deleted` (`category_name`, `deleted`) COMMENT '产品分类名称唯一索引（未删除范围）',
    KEY `idx_deleted_update_time` (`deleted`, `update_time`) COMMENT '逻辑删除过滤与更新时间排序索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP产品分类表';

-- 2) 项目分类表：作为“项目分类固定可选项”的主数据表
CREATE TABLE IF NOT EXISTS `apqp_project_category` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `category_name` VARCHAR(100) NOT NULL COMMENT '项目分类名称（未删除范围内唯一）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name_deleted` (`category_name`, `deleted`) COMMENT '项目分类名称唯一索引（未删除范围）',
    KEY `idx_deleted_update_time` (`deleted`, `update_time`) COMMENT '逻辑删除过滤与更新时间排序索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP项目分类表';

-- 3) 产品分类-项目分类关联表：维护多对多关系
CREATE TABLE IF NOT EXISTS `apqp_product_category_project_category_ref` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `product_category_id` BIGINT(20) NOT NULL COMMENT '产品分类ID（逻辑关联 apqp_product_category.id）',
    `project_category_id` BIGINT(20) NOT NULL COMMENT '项目分类ID（逻辑关联 apqp_project_category.id）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pc_pj_deleted` (`product_category_id`, `project_category_id`, `deleted`) COMMENT '产品分类与项目分类唯一关联（未删除范围）',
    KEY `idx_product_category_id_deleted` (`product_category_id`, `deleted`) COMMENT '按产品分类查询关联关系（逻辑删除过滤）',
    KEY `idx_project_category_id_deleted` (`project_category_id`, `deleted`) COMMENT '按项目分类查询关联关系（逻辑删除过滤）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP产品分类-项目分类关联表';

-- 4) 项目表（占位）：用于“删除产品分类时引用校验”
-- 说明：当前 emc_formula 库中尚无 apqp_project 表；为满足“产品分类删除引用校验”，先创建最小字段集合。
-- 后续《项目管理列表》模块开发时，会在此表上补齐/调整完整字段结构。
CREATE TABLE IF NOT EXISTS `apqp_project` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `product_category_id` BIGINT(20) DEFAULT NULL COMMENT '产品分类ID（逻辑关联 apqp_product_category.id，用于引用校验）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_product_category_id_deleted` (`product_category_id`, `deleted`) COMMENT '引用校验统计索引（按产品分类过滤未删除项目）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='APQP项目表（占位，后续按项目管理模块扩展）';
