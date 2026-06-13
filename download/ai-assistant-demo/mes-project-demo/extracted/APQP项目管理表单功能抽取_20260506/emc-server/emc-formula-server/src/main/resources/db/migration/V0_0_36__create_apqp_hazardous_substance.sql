-- ============================================================
-- 客户有害物质管理 - 创建客户有害物质表（最新表 + 履历表）
-- TASK-001: 客户有害物质管理-数据库设计
-- 创建时间: 2025-12-26
-- 说明：不创建外键约束，仅通过 customer_id 逻辑关联 apqp_customer.id
-- ============================================================

-- 客户有害物质最新表：每客户仅保留一条最新记录
CREATE TABLE IF NOT EXISTS `apqp_hazardous_substance` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `customer_id` BIGINT(20) NOT NULL COMMENT '客户ID（逻辑关联 apqp_customer.id）',
    `file_uuid` VARCHAR(64) NOT NULL COMMENT '文件UUID（文件服务返回）',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名称（用于展示）',
    `description` VARCHAR(500) NOT NULL COMMENT '更新描述',
    `updater_name` VARCHAR(50) DEFAULT NULL COMMENT '更新人姓名（用于展示，可为空）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（最新版本更新时间）',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_id` (`customer_id`) COMMENT '每客户仅一条最新记录',
    KEY `idx_deleted_update_time` (`deleted`, `update_time`) COMMENT '列表分页与逻辑删除过滤',
    KEY `idx_file_uuid` (`file_uuid`) COMMENT '按文件标识检索'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户有害物质最新表';

-- 客户有害物质更新履历表：记录每次上传/更新的历史
CREATE TABLE IF NOT EXISTS `apqp_hazardous_substance_history` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `customer_id` BIGINT(20) NOT NULL COMMENT '客户ID（逻辑关联 apqp_customer.id）',
    `file_uuid` VARCHAR(64) NOT NULL COMMENT '文件UUID（文件服务返回）',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名称（用于展示）',
    `description` VARCHAR(500) NOT NULL COMMENT '更新描述',
    `updater_name` VARCHAR(50) DEFAULT NULL COMMENT '更新人姓名（用于展示，可为空）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间（履历记录时间）',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_customer_id_update_time` (`customer_id`, `update_time`) COMMENT '按客户查询履历（时间倒序）',
    KEY `idx_deleted` (`deleted`) COMMENT '逻辑删除过滤',
    KEY `idx_file_uuid` (`file_uuid`) COMMENT '按文件标识检索'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户有害物质更新履历表';
