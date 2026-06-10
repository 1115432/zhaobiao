-- ============================================================
-- 招标文件解析 - AI 助手对话框 DDL
-- 数据库：ry-vue
-- 执行时间：2026-06-08
-- 执行顺序：先 session 后 message
-- 约束：无外键约束，子表通过索引逻辑关联主表
-- ============================================================

USE `ry-vue`;

-- 1. AI 助手会话表
CREATE TABLE `bid_ai_chat_session` (
  `id`               bigint       NOT NULL                COMMENT '主键ID（雪花算法）',
  `project_id`       bigint       NOT NULL                COMMENT '关联投标项目ID',
  `user_id`          bigint       NOT NULL                COMMENT '所属用户ID',
  `parse_result_id`  bigint       DEFAULT NULL            COMMENT '关联解析文件ID，全局对话时为NULL',
  `context_mode`     varchar(16)  NOT NULL DEFAULT 'file' COMMENT '上下文模式：file=当前解析文件，global=全局对话',
  `model_code`       varchar(32)  NOT NULL DEFAULT 'deepseek' COMMENT '模型编码：deepseek/glm/kimi',
  `title`            varchar(200) DEFAULT '新对话'         COMMENT '会话标题，默认首条用户问题摘要',
  `message_count`    int          DEFAULT 0               COMMENT '消息条数',
  `is_valid`         tinyint(1)   DEFAULT 1               COMMENT '是否有效（逻辑删除）',
  `create_user`      bigint       DEFAULT NULL            COMMENT '创建人',
  `create_time`      datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`      bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`      datetime     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `tenant_id`        bigint       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_project` (`user_id`, `project_id`, `is_valid`),
  KEY `idx_parse_result` (`parse_result_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件解析-AI助手会话表';

-- 2. AI 助手消息表
CREATE TABLE `bid_ai_chat_message` (
  `id`           bigint       NOT NULL                COMMENT '主键ID（雪花算法）',
  `session_id`   bigint       NOT NULL                COMMENT '所属会话ID',
  `role`         varchar(16)  NOT NULL                COMMENT '角色：user/assistant',
  `content`      longtext     NOT NULL                COMMENT '消息正文',
  `model_code`   varchar(32)  DEFAULT NULL            COMMENT 'AI回复所用模型（assistant 时有值）',
  `rag_refs`     text         DEFAULT NULL            COMMENT '知识库引用JSON：[{kbName,sourceFile,snippet}]',
  `seq_no`       int          NOT NULL                COMMENT '会话内消息序号，从1递增',
  `is_valid`     tinyint(1)   DEFAULT 1               COMMENT '是否有效',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_seq` (`session_id`, `seq_no`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件解析-AI助手消息表';
