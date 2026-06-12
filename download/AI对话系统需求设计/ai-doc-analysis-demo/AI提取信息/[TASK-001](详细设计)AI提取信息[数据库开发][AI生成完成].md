# [TASK-001] AI提取信息 - 数据库开发完成

## 1. 任务概述

基于[详细设计]AI提取信息文档，执行数据库DDL建表操作，为AI文档分析系统创建数据持久化支撑。

## 2. 数据库变更记录

| 序号 | 操作类型 | 表名 | 说明 |
|------|----------|------|------|
| 1 | 新增 | doc_info | 文档信息表，存储上传文档的元数据与全文内容 |
| 2 | 新增 | doc_analysis_result | 分析结果表，存储AI提取的结构化信息 |
| 3 | 新增 | chat_history | 对话历史表，存储多轮对话记录 |

## 3. 表结构详情

### 3.1 doc_info（文档信息表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| id | BIGINT | 是 | 自增 | 文档ID（主键） |
| file_name | VARCHAR(255) | 是 | - | 文件名称 |
| file_size | BIGINT | 是 | - | 文件大小(字节) |
| content | TEXT | 是 | - | 文档全文内容 |
| upload_path | VARCHAR(500) | 是 | - | 上传存储路径 |
| page_count | INT | 否 | 0 | 文档页数 |
| created_at | DATETIME | 是 | CURRENT_TIMESTAMP | 上传时间 |

### 3.2 doc_analysis_result（分析结果表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| id | BIGINT | 是 | 自增 | 结果ID（主键） |
| doc_id | BIGINT | 是 | - | 文档ID（关联doc_info.id） |
| category | VARCHAR(100) | 是 | - | 信息类别 |
| content | TEXT | 是 | - | 提取内容 |
| confidence | VARCHAR(10) | 否 | 中 | 置信度(高/中/低) |
| created_at | DATETIME | 是 | CURRENT_TIMESTAMP | 提取时间 |

**索引**：idx_doc_id(doc_id)

### 3.3 chat_history（对话历史表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| id | BIGINT | 是 | 自增 | 记录ID（主键） |
| session_id | VARCHAR(64) | 是 | - | 会话ID |
| role | VARCHAR(20) | 是 | - | 角色(user/assistant/system) |
| content | LONGTEXT | 是 | - | 消息内容 |
| created_at | DATETIME | 是 | CURRENT_TIMESTAMP | 消息时间 |

**索引**：idx_session_id(session_id)

## 4. 表关系说明

- doc_info 1:N doc_analysis_result（通过doc_id逻辑关联，无外键约束）
- doc_info 1:N chat_history（通过session_id逻辑关联，无外键约束）

## 5. 规范说明

- 所有表均使用InnoDB引擎，utf8mb4字符集
- 所有字段均包含中文含义注释
- 按规范要求，不创建外键约束，表间通过应用层逻辑关联
- 时间字段统一使用DATETIME类型，默认值为CURRENT_TIMESTAMP

## 6. DDL文件

详见：[TASK-001](详细设计)AI提取信息-DDL.sql
