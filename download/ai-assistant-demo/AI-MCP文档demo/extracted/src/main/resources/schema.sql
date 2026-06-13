-- ============================================================
-- AI文档分析系统 - 数据库建表脚本
-- 数据库: ai-demo
-- 字符集: utf8mb4
-- ============================================================

-- 文档信息表：存储上传文档的基本信息和全文内容
CREATE TABLE IF NOT EXISTS `doc_info` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文档ID',
  `file_name`   VARCHAR(255) NOT NULL                COMMENT '文件名称',
  `file_size`   BIGINT       NOT NULL                COMMENT '文件大小(字节)',
  `content`     LONGTEXT     NOT NULL                COMMENT '文档全文内容',
  `upload_path` VARCHAR(500) NOT NULL                COMMENT '上传存储路径',
  `page_count`  INT          DEFAULT 0               COMMENT '文档页数',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文档信息表';

-- 分析结果表：存储AI对文档分析后提取的关键信息
CREATE TABLE IF NOT EXISTS `doc_analysis_result` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  `doc_id`      BIGINT       NOT NULL                COMMENT '文档ID',
  `category`    VARCHAR(100) NOT NULL                COMMENT '信息类别',
  `content`     LONGTEXT     NOT NULL                COMMENT '提取内容',
  `confidence`  VARCHAR(10)  DEFAULT '中'            COMMENT '置信度(高/中/低)',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提取时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`),
  CONSTRAINT `fk_result_doc` FOREIGN KEY (`doc_id`) REFERENCES `doc_info`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分析结果表';

-- 对话历史表：存储用户与AI的对话消息记录
CREATE TABLE IF NOT EXISTS `chat_history` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `session_id`  VARCHAR(64)  NOT NULL                COMMENT '会话ID',
  `role`        VARCHAR(20)  NOT NULL                COMMENT '角色(user/assistant/system)',
  `content`     LONGTEXT     NOT NULL                COMMENT '消息内容',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息时间',
  PRIMARY KEY (`id`),
  INDEX `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='对话历史表';
