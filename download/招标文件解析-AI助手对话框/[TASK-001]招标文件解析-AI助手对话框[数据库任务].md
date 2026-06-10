# [TASK-001] 招标文件解析-AI助手对话框 — 数据库任务

## 要做什么？

在 `ry-vue` 库执行详设 2.1 节 DDL，新增 AI 助手会话与消息两张业务表。本次不修改已有业务表结构。

---

## 建表 DDL

执行顺序：先 `bid_ai_chat_session`，后 `bid_ai_chat_message`。

```sql
-- ============================================================
-- 招标文件解析 - AI 助手对话框 DDL
-- 数据库：ry-vue
-- 执行顺序：先 session 后 message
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
```

---

## 表关系

| 关系 | 说明 |
|------|------|
| bid_project 1:N bid_ai_chat_session | 按项目隔离会话 |
| bid_parse_result 0..1:N bid_ai_chat_session | file 模式可选关联解析文件 |
| bid_ai_chat_session 1:N bid_ai_chat_message | 会话包含有序消息 |
| sys_user 1:N bid_ai_chat_session | 用户仅可管理自己的会话（BR-005） |

---

## 修改表

本次 **不修改** 已有业务表结构。`bid_parse_result.rag_context` 与 `bid_ai_chat_message.rag_refs` 职责分离。

---

## 索引清单

| 表 | 索引名 | 字段 |
|----|--------|------|
| bid_ai_chat_session | PRIMARY | id |
| bid_ai_chat_session | idx_user_project | user_id, project_id, is_valid |
| bid_ai_chat_session | idx_parse_result | parse_result_id |
| bid_ai_chat_session | idx_update_time | update_time |
| bid_ai_chat_message | PRIMARY | id |
| bid_ai_chat_message | idx_session_seq | session_id, seq_no |
| bid_ai_chat_message | idx_session_id | session_id |

---

## rag_refs JSON 约定

| 字段 | 说明 |
|------|------|
| kbName | 知识库名称 |
| sourceFile | 来源文件名 |
| snippet | 引用片段摘要（≤200字） |

---

## 初始化数据

无。本次无需初始化数据。

---

## 引用表（已存在，不执行 DDL）

| 表 | 库 | 状态 |
|----|-----|------|
| bid_parse_result | ry-vue | 已存在 |
| project_knowledge_base_mount | ry-vue | 已存在 |
| rag_knowledge_base / rag_knowledge_file | ry-vue | 已存在 |
| ai_session / ai_message | ry-ai-chat | 通用 AI 平台表，不复用 |
