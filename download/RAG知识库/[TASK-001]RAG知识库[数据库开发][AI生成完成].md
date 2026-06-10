# RAG知识库 数据库开发文档

## 一、任务概述

| 项目 | 内容 |
|------|------|
| 需求ID | 321335018248425472 |
| 任务编号 | TASK-001 |
| 模块名称 | RAG知识库 |
| 开发类型 | 数据库开发（新增DDL） |
| 数据库 | ry-vue |
| 执行状态 | ✅ AI生成完成 |

## 二、数据库变更清单

| 序号 | 表名 | 说明 | 操作类型 |
|------|------|------|---------|
| 1 | rag_knowledge_base | RAG知识库主表 | 新增 |
| 2 | rag_knowledge_file | 知识库文件表 | 新增 |
| 3 | rag_capacity | 容量配置表 | 新增 |
| 4 | rag_vector_task | 向量化任务表 | 新增 |
| 5 | project_knowledge_base_mount | 项目知识库挂载关系表 | 新增 |

> 本次不修改已有业务表（bid_knowledge_item、bid_project 等），案例库/行业标准库语义检索通过 RAG 服务间接引用。

## 三、各表结构详情

### 3.1 RAG知识库主表（rag_knowledge_base）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键-雪花算法 |
| name | varchar(100) | 是 | - | 知识库名称 |
| description | varchar(500) | 否 | NULL | 知识库描述 |
| icon | varchar(16) | 否 | 📚 | 图标emoji |
| icon_color | varchar(16) | 否 | #8a5fc8 | 图标颜色 |
| attr | varchar(16) | 是 | personal | 属性（global/project/personal） |
| file_count | int | 否 | 0 | 文件数 |
| total_size | bigint | 否 | 0 | 总大小（字节） |
| vector_count | int | 否 | 0 | 向量总数 |
| mount_count | int | 否 | 0 | 挂载次数 |
| collection_name | varchar(128) | 否 | NULL | Milvus集合名 |
| embedding_dimension | int | 否 | 1024 | 向量维度 |
| index_type | varchar(32) | 否 | IVF_FLAT | 索引类型 |
| metric_type | varchar(32) | 否 | COSINE | 距离度量 |
| project_id | bigint | 否 | NULL | 项目属性库关联项目ID |
| create_by | bigint | 是 | - | 创建人 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| update_by | bigint | 否 | NULL | 更新人 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| del_flag | char(1) | 否 | 0 | 删除标志（0正常 2删除） |

索引：PRIMARY KEY(id), idx_attr(attr, del_flag), idx_create_by(create_by, del_flag), idx_project_id(project_id)

### 3.2 RAG知识库文件表（rag_knowledge_file）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键-雪花算法 |
| kb_id | bigint | 是 | - | 知识库ID |
| file_name | varchar(255) | 是 | - | 文件名 |
| file_type | varchar(16) | 是 | - | 文件类型 |
| file_size | bigint | 是 | - | 文件大小（字节） |
| minio_path | varchar(500) | 是 | - | MinIO存储路径 |
| parse_status | tinyint | 否 | 0 | 解析状态（0待/1中/2成功/3失败） |
| parse_error | varchar(500) | 否 | NULL | 解析错误信息 |
| vector_count | int | 否 | 0 | 向量数 |
| vector_status | tinyint | 否 | 0 | 向量化状态（0待/1中/2成功/3失败） |
| vector_error | varchar(500) | 否 | NULL | 向量化错误信息 |
| chunks | int | 否 | 0 | 分块数 |
| create_by | bigint | 是 | - | 上传人 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 上传时间 |
| update_by | bigint | 否 | NULL | 更新人 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| del_flag | char(1) | 否 | 0 | 删除标志（0正常 2删除） |

索引：PRIMARY KEY(id), idx_kb_id(kb_id, del_flag), idx_parse_status(parse_status)

### 3.3 RAG容量配置表（rag_capacity）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键-雪花算法 |
| owner_type | varchar(16) | 是 | - | 所有者类型（tenant/user） |
| owner_id | bigint | 是 | - | 所有者ID |
| total_capacity | bigint | 否 | 5368709120 | 总容量（字节，默认5GB） |
| used_capacity | bigint | 否 | 0 | 已用容量（字节） |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |

索引：PRIMARY KEY(id), UNIQUE uk_owner(owner_type, owner_id)

### 3.4 RAG向量化任务表（rag_vector_task）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键-雪花算法 |
| kb_id | bigint | 是 | - | 知识库ID |
| file_id | bigint | 是 | - | 文件ID |
| task_type | varchar(16) | 是 | - | 任务类型（parse/vector/reparse） |
| status | tinyint | 否 | 0 | 状态（0待/1中/2成功/3失败） |
| error_msg | varchar(1000) | 否 | NULL | 错误信息 |
| chunk_count | int | 否 | 0 | 分块数量 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| finish_time | datetime | 否 | NULL | 完成时间 |

索引：PRIMARY KEY(id), idx_file_id(file_id), idx_status(status)

### 3.5 项目知识库挂载关系表（project_knowledge_base_mount）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | - | 主键-雪花算法 |
| project_id | bigint | 是 | - | 投标项目ID |
| kb_id | bigint | 是 | - | 知识库ID |
| mount_user | bigint | 是 | - | 挂载操作人 |
| mount_time | datetime | 否 | CURRENT_TIMESTAMP | 挂载时间 |
| del_flag | char(1) | 否 | 0 | 删除标志（0正常 2删除） |

索引：PRIMARY KEY(id), UNIQUE uk_project_kb(project_id, kb_id, del_flag), idx_kb_id(kb_id)

## 四、表关系说明

| 关系 | 说明 |
|------|------|
| rag_knowledge_base → rag_knowledge_file | 1:N，一个知识库包含多个文件 |
| rag_knowledge_base → project_knowledge_base_mount | 1:N，知识库可被多个项目挂载 |
| bid_project → project_knowledge_base_mount | 1:N，项目可挂载多个知识库 |
| rag_knowledge_file → rag_vector_task | 1:N，文件解析/向量化产生异步任务 |
| rag_capacity | 按 tenant/user 维度独立统计容量 |

## 五、数据库变更DDL文件

| 文件名 | 说明 |
|--------|------|
| `[TASK-001]RAG知识库-DDL.sql` | 本次增量DDL脚本（ry-vue库） |
| `src/server/sql/rag_knowledge_ddl.sql` | 工程内同步DDL脚本 |

## 六、执行记录

| 序号 | 操作 | 表名 | 执行结果 |
|------|------|------|---------|
| 1 | CREATE TABLE | rag_knowledge_base | ✅ 成功 |
| 2 | CREATE TABLE | rag_knowledge_file | ✅ 成功 |
| 3 | CREATE TABLE | rag_capacity | ✅ 成功 |
| 4 | CREATE TABLE | rag_vector_task | ✅ 成功 |
| 5 | CREATE TABLE | project_knowledge_base_mount | ✅ 成功 |

## 七、约束说明

- 所有变更均未使用外键约束（遵循项目规范）
- 子表通过 kb_id、project_id、file_id 等字段逻辑关联主表
- rag_capacity 租户/用户记录于首次上传前按 owner_type + owner_id 初始化，total_capacity 默认 5368709120（5GB），本次不预置初始化数据
- Entity/Mapper 同步由后端开发任务（TASK-002）负责

## 八、状态枚举参考

| 域 | 字段 | 取值 | 含义 |
|----|------|------|------|
| 解析/向量化 | parse_status / vector_status | 0 | 待处理 |
| | | 1 | 进行中 |
| | | 2 | 成功 |
| | | 3 | 失败 |
| 知识库属性 | attr | global | 全局库 |
| | | project | 项目库 |
| | | personal | 个人库 |
| 任务类型 | task_type | parse | 解析 |
| | | vector | 向量化 |
| | | reparse | 重新解析 |
