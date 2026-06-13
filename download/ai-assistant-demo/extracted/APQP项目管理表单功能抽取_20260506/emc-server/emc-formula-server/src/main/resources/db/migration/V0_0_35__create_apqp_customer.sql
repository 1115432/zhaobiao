-- ============================================================
-- 客户管理功能 - 创建客户表
-- TASK-001: 客户管理数据库设计
-- 创建时间: 2025-12-19
-- ============================================================

-- 客户表：用于存储客户主数据信息
CREATE TABLE IF NOT EXISTS `apqp_customer` (
    `id` BIGINT(20) NOT NULL COMMENT '主键ID，雪花算法生成',
    `name` VARCHAR(100) NOT NULL COMMENT '客户名称',
    `code` VARCHAR(50) NOT NULL COMMENT '客户代码',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_code` (`code`) COMMENT '客户代码索引，支持按客户代码查询',
    KEY `idx_deleted` (`deleted`) COMMENT '删除标记索引，支持逻辑删除过滤'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';
