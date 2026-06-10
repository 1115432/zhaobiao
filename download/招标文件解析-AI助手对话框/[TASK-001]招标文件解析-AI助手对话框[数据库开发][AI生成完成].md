# 招标文件解析-AI助手对话框 数据库开发文档

## 一、任务概述

| 项目 | 内容 |
|------|------|
| 需求ID | 321585411045937152 |
| 任务编号 | TASK-001 |
| 模块名称 | 招标文件解析-AI助手对话框 |
| 开发类型 | 数据库开发（新增DDL） |
| 数据库 | ry-vue |
| 执行状态 | ✅ AI生成完成 |

## 二、数据库变更清单

| 序号 | 表名 | 说明 | 操作类型 |
|------|------|------|---------|
| 1 | bid_ai_chat_session | AI助手会话表 | 新增 |
| 2 | bid_ai_chat_message | AI助手消息表 | 新增 |

> 本次不修改已有业务表结构。`bid_parse_result.rag_context`（解析阶段 RAG 留痕）与 `bid_ai_chat_message.rag_refs`（对话问答 RAG 引用）职责分离。

## 三、各表结构详情

### 3.1 AI助手会话表（bid_ai_chat_session）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键ID（雪花算法） |
| project_id | bigint | 是 | - | 关联投标项目ID |
| user_id | bigint | 是 | - | 所属用户ID |
| parse_result_id | bigint | 否 | NULL | 关联解析文件ID，全局对话时为NULL |
| context_mode | varchar(16) | 是 | file | 上下文模式（file=当前解析文件，global=全局对话） |
| model_code | varchar(32) | 是 | deepseek | 模型编码（deepseek/glm/kimi） |
| title | varchar(200) | 否 | 新对话 | 会话标题，默认首条用户问题摘要 |
| message_count | int | 否 | 0 | 消息条数 |
| is_valid | tinyint(1) | 否 | 1 | 是否有效（逻辑删除） |
| create_user | bigint | 否 | NULL | 创建人 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| update_user | bigint | 否 | NULL | 更新人 |
| update_time | datetime | 否 | ON UPDATE | 最后更新时间 |
| tenant_id | bigint | 否 | NULL | 租户ID |

索引：PRIMARY KEY(id), idx_user_project(user_id, project_id, is_valid), idx_parse_result(parse_result_id), idx_update_time(update_time)

### 3.2 AI助手消息表（bid_ai_chat_message）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键ID（雪花算法） |
| session_id | bigint | 是 | - | 所属会话ID |
| role | varchar(16) | 是 | - | 角色（user/assistant） |
| content | longtext | 是 | - | 消息正文 |
| model_code | varchar(32) | 否 | NULL | AI回复所用模型（assistant 时有值） |
| rag_refs | text | 否 | NULL | 知识库引用JSON |
| seq_no | int | 是 | - | 会话内消息序号，从1递增 |
| is_valid | tinyint(1) | 否 | 1 | 是否有效 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |

索引：PRIMARY KEY(id), idx_session_seq(session_id, seq_no), idx_session_id(session_id)

## 四、表关系说明

| 关系 | 说明 |
|------|------|
| bid_project → bid_ai_chat_session | 1:N，按项目隔离会话 |
| bid_parse_result → bid_ai_chat_session | 0..1:N，file 模式可选关联解析文件 |
| bid_ai_chat_session → bid_ai_chat_message | 1:N，会话包含有序消息 |
| sys_user → bid_ai_chat_session | 1:N，用户仅可管理自己的会话（BR-005） |

## 五、rag_refs JSON 约定

| 字段 | 说明 |
|------|------|
| kbName | 知识库名称 |
| sourceFile | 来源文件名 |
| snippet | 引用片段摘要（≤200字） |

## 六、数据库变更DDL文件

| 文件名 | 说明 |
|--------|------|
| `[TASK-001]招标文件解析-AI助手对话框-DDL.sql` | 本次增量DDL脚本（ry-vue库） |
| `src/server/sql/ai_chat_ddl.sql` | 工程内同步DDL脚本 |

## 七、执行记录

| 序号 | 操作 | 表名 | 执行结果 |
|------|------|------|---------|
| 1 | CREATE TABLE | bid_ai_chat_session | ✅ 成功 |
| 2 | CREATE TABLE | bid_ai_chat_message | ✅ 成功 |

## 八、约束说明

- 所有变更均未使用外键约束（遵循项目规范）
- 子表通过 project_id、parse_result_id、session_id 等字段逻辑关联主表
- 不复用 `ry-ai-chat` 库的 `ai_session/ai_message`（通用 AI 平台表），业务会话独立建表
- 本次无需初始化数据
- Entity/Mapper 同步由后端开发任务（TASK-002）负责

## 九、状态枚举参考

| 域 | 字段 | 取值 | 含义 |
|----|------|------|------|
| 上下文模式 | context_mode | file | 当前解析文件 |
| | | global | 全局对话 |
| 消息角色 | role | user | 用户消息 |
| | | assistant | AI回复 |
| 模型编码 | model_code | deepseek | DeepSeek |
| | | glm | 智谱GLM |
| | | kimi | Kimi |
