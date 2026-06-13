# [TASK-001] AI提取信息 - 数据库任务

## 一、要做什么？

根据详细设计文档，创建AI文档分析系统所需的3张数据库表。

## 二、建表DDL

### 2.1 文档信息表 doc_info

```sql
CREATE TABLE `doc_info` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文档ID',
  `file_name`   VARCHAR(255) NOT NULL                COMMENT '文件名称',
  `file_size`   BIGINT       NOT NULL                COMMENT '文件大小(字节)',
  `content`     TEXT         NOT NULL                COMMENT '文档全文内容',
  `upload_path` VARCHAR(500) NOT NULL                COMMENT '上传存储路径',
  `page_count`  INT          DEFAULT 0               COMMENT '文档页数',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文档信息表';
```

### 2.2 分析结果表 doc_analysis_result

```sql
CREATE TABLE `doc_analysis_result` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  `doc_id`      BIGINT       NOT NULL                COMMENT '文档ID',
  `category`    VARCHAR(100) NOT NULL                COMMENT '信息类别',
  `content`     TEXT         NOT NULL                COMMENT '提取内容',
  `confidence`  VARCHAR(10)  DEFAULT '中'            COMMENT '置信度(高/中/低)',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提取时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`),
  CONSTRAINT `fk_result_doc` FOREIGN KEY (`doc_id`) REFERENCES `doc_info`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分析结果表';
```

### 2.3 对话历史表 chat_history

```sql
CREATE TABLE `chat_history` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `session_id`  VARCHAR(64)  NOT NULL                COMMENT '会话ID',
  `role`        VARCHAR(20)  NOT NULL                COMMENT '角色(user/assistant/system)',
  `content`     LONGTEXT     NOT NULL                COMMENT '消息内容',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息时间',
  PRIMARY KEY (`id`),
  INDEX `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='对话历史表';
```

## 三、表关系

- doc_info 1:N doc_analysis_result（外键 `fk_result_doc`，级联删除）
- chat_history 通过 session_id 逻辑关联，无外键约束

## 四、需初始化的数据

无。三张表均为业务运行时动态写入，无需预置数据。
