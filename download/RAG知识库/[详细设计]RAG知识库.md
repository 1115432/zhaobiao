# [详细设计]RAG知识库

---

## 1. 概述

### 1.1 文档目的

本文档为「知识库与成本管理（PC端）— RAG知识库」子需求的详细设计，指导后端接口、数据库、前端页面对接及 AI 助手语义检索联调。设计严格依据需求文档、概要设计与原型，不扩展范围外功能。

### 1.2 系统范围

| 模块 | 状态 | 说明 |
|------|------|------|
| RAG 知识库管理 | <span style="color:red">（新增）</span> | 知识库 CRUD、容量查询、Milvus 集合注册 |
| RAG 知识文件管理 | <span style="color:red">（新增）</span> | 上传、解析、向量化、语义检索、重解析 |
| 项目知识挂载 | <span style="color:red">（新增）</span> | 项目维度挂载/卸载知识库 |
| 知识子库语义检索 | <span style="color:yellow">（修改）</span> | 案例库、行业标准库 Tab 增加语义检索入口 |
| AI 助手 RAG 注入 | <span style="color:yellow">（修改）</span> | 按项目挂载库检索后注入对话上下文 |
| 知识子库 CRUD | **（引用）** | 沿用 `KnowledgeController` / `KnowledgeServiceImpl` |
| 模板库、成本分析 | **（引用）** | 不在本次实现范围，保持现状 |

### 1.3 现状与差异（调研结论）

**已有能力（可复用）：**

- 后端：`KnowledgeController`（引用）、`KnowledgeServiceImpl`（引用）、`BidKnowledgeItem` 等实体（引用）；`AiRagContextServiceImpl`（修改，当前仅关键词检索 `bid_knowledge_item`）。
- 前端：RAG 双 Tab 页面、项目挂载页面、知识子库五 Tab 已按原型实现，**当前使用 Mock 数据**（`src/front/src/mock/rag.js`）。
- 数据库 `ry-vue`：已有 `bid_knowledge_item`、`bid_competitor`、`bid_project` 等表；**不存在** `rag_knowledge_base` 等 RAG 相关表。
- 文件存储：项目现有 `FileUploadUtils` 本地存储（引用）；RAG 文件需 **MinIO 对象存储**（新增，参考 Demo）。

**本次必须补齐：**

1. 五张 RAG 数据表 + Milvus 向量集合管理；
2. RAG 后端 Controller / Service / Mapper 全链路；
3. 异步解析向量化任务流水线；
4. 前端 Mock 替换为真实 API；
5. `AiRagContextServiceImpl` 切换为向量语义检索；
6. MCP `get_file_by_rag` 对接（路径 `/rag/kb/mcp/search`）。

### 1.4 设计原则

- **复用优先**：知识子库、竞争对手、模板库逻辑不重复实现；RAG 检索服务作为公共能力被 AI 助手、知识子库、MCP 共用。
- **分层一致**：沿用 RuoYi 架构 Controller → Service → Mapper；ID 使用雪花算法（与 `KnowledgeServiceImpl.generateId()` 一致）。
- **属性隔离**：知识库按 global / project / personal 控制可见与操作范围。
- **伪代码原则**：详设描述「做什么」，不写具体方法调用、注解、SQL 细节（DDL 章节除外）。

### 1.5 Demo 参考说明

已参考系统 Demo「RAG知识库demo」（ID: 315771274277638144），解压目录：

`E:\Code\bid_cost\download\demo-rag\RAG知识库Demo\RAG知识库Demo\`

| 目录/文件 | 核心逻辑 | 与本次任务关联 |
|-----------|----------|----------------|
| `backend/controller/RagKbController.java` | 知识库 CRUD、MCP 检索入口 | 接口路径与职责直接复用 |
| `backend/controller/RagFileController.java` | 文件上传/删除/重解析 | 向量化流水线参考 |
| `backend/controller/ProjectKbMountController.java` | 挂载/卸载/列表 | 项目挂载模块参考 |
| `backend/service/RagKbServiceImpl.java` | 创建库时注册 Milvus、MCP 多库检索 | 核心业务逻辑参考 |
| `backend/service/RagFileServiceImpl.java` | 解析分块、写入向量 | 异步任务参考 |
| `backend/service/MilvusServiceImpl.java` | Milvus REST 封装 | 向量引擎对接参考 |
| `ddl.sql` | 五表 DDL | 表结构基础（需补充 `mount_count` 等字段） |
| `frontend/api/ragKbApi.js` | 前端 API 封装 | 对接路径参考 |
| `mcp/file-processor.js` | `get_file_by_rag` 实现 | MCP 联调参考 |

### 1.6 参考文档

| 文档 | 文件序号 |
|------|----------|
| [需求文件]知识库与成本管理（PC端）-RAG版 | 321589558851883008 |
| [概要设计]RAG知识库 | 321590643205296128 |
| [资料]详细设计模板 | 系统库 |
| 业务流程图 / 时序图 / 类图 / ER 图 | 321591639138586625 等 |

---

## 2. 数据库设计

### 2.1 新增表 <span style="color:red">（新增）</span>

本次新增 5 张表，数据库 `ry-vue`。状态字段与需求文档对齐：解析/向量化状态 0=待、1=进行中、2=成功、3=失败。

```sql
-- =====================================================
-- RAG 知识库模块 DDL（ry-vue）
-- 执行顺序：按表编号依次执行
-- =====================================================

-- 1. RAG 知识库主表
CREATE TABLE `rag_knowledge_base` (
  `id`                  bigint       NOT NULL                COMMENT '主键-雪花算法',
  `name`                varchar(100) NOT NULL                COMMENT '知识库名称',
  `description`         varchar(500) DEFAULT NULL            COMMENT '知识库描述',
  `icon`                varchar(16)  DEFAULT '📚'            COMMENT '图标emoji',
  `icon_color`          varchar(16)  DEFAULT '#8a5fc8'       COMMENT '图标颜色',
  `attr`                varchar(16)  NOT NULL DEFAULT 'personal' COMMENT '属性: global/project/personal',
  `file_count`          int          DEFAULT 0               COMMENT '文件数',
  `total_size`          bigint       DEFAULT 0               COMMENT '总大小(字节)',
  `vector_count`        int          DEFAULT 0               COMMENT '向量总数',
  `mount_count`         int          DEFAULT 0               COMMENT '挂载次数',
  `collection_name`     varchar(128) DEFAULT NULL            COMMENT 'Milvus集合名',
  `embedding_dimension` int          DEFAULT 1024            COMMENT '向量维度',
  `index_type`          varchar(32)  DEFAULT 'IVF_FLAT'      COMMENT '索引类型',
  `metric_type`         varchar(32)  DEFAULT 'COSINE'        COMMENT '距离度量',
  `project_id`          bigint       DEFAULT NULL            COMMENT '项目属性库关联项目ID',
  `create_by`           bigint       NOT NULL                COMMENT '创建人',
  `create_time`         datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`           bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`         datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`            char(1)      DEFAULT '0'             COMMENT '删除标志 0正常 2删除',
  PRIMARY KEY (`id`),
  KEY `idx_attr` (`attr`, `del_flag`),
  KEY `idx_create_by` (`create_by`, `del_flag`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库主表';

-- 2. RAG 知识库文件表
CREATE TABLE `rag_knowledge_file` (
  `id`             bigint       NOT NULL                COMMENT '主键-雪花算法',
  `kb_id`          bigint       NOT NULL                COMMENT '知识库ID',
  `file_name`      varchar(255) NOT NULL                COMMENT '文件名',
  `file_type`      varchar(16)  NOT NULL                COMMENT '文件类型',
  `file_size`      bigint       NOT NULL                COMMENT '文件大小(字节)',
  `minio_path`     varchar(500) NOT NULL                COMMENT 'MinIO存储路径',
  `parse_status`   tinyint      DEFAULT 0               COMMENT '解析状态 0待1中2成功3失败',
  `parse_error`    varchar(500) DEFAULT NULL            COMMENT '解析错误信息',
  `vector_count`   int          DEFAULT 0               COMMENT '向量数',
  `vector_status`  tinyint      DEFAULT 0               COMMENT '向量化状态 0待1中2成功3失败',
  `vector_error`   varchar(500) DEFAULT NULL            COMMENT '向量化错误信息',
  `chunks`         int          DEFAULT 0               COMMENT '分块数',
  `create_by`      bigint       NOT NULL                COMMENT '上传人',
  `create_time`    datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `update_by`      bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`    datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`       char(1)      DEFAULT '0'             COMMENT '删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_kb_id` (`kb_id`, `del_flag`),
  KEY `idx_parse_status` (`parse_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库文件表';

-- 3. RAG 容量配置表
CREATE TABLE `rag_capacity` (
  `id`             bigint      NOT NULL                COMMENT '主键-雪花算法',
  `owner_type`     varchar(16) NOT NULL                COMMENT '所有者类型 tenant/user',
  `owner_id`       bigint      NOT NULL                COMMENT '所有者ID',
  `total_capacity` bigint      DEFAULT 5368709120      COMMENT '总容量(字节,默认5GB)',
  `used_capacity`  bigint      DEFAULT 0               COMMENT '已用容量(字节)',
  `update_time`    datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_owner` (`owner_type`, `owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG容量配置表';

-- 4. RAG 向量化任务表
CREATE TABLE `rag_vector_task` (
  `id`          bigint       NOT NULL                COMMENT '主键-雪花算法',
  `kb_id`       bigint       NOT NULL                COMMENT '知识库ID',
  `file_id`     bigint       NOT NULL                COMMENT '文件ID',
  `task_type`   varchar(16)  NOT NULL                COMMENT '任务类型 parse/vector/reparse',
  `status`      tinyint      DEFAULT 0               COMMENT '状态 0待1中2成功3失败',
  `error_msg`   varchar(1000) DEFAULT NULL           COMMENT '错误信息',
  `chunk_count` int          DEFAULT 0               COMMENT '分块数量',
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` datetime     DEFAULT NULL            COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG向量化任务表';

-- 5. 项目知识库挂载关系表
CREATE TABLE `project_knowledge_base_mount` (
  `id`          bigint   NOT NULL                COMMENT '主键-雪花算法',
  `project_id`  bigint   NOT NULL                COMMENT '投标项目ID',
  `kb_id`       bigint   NOT NULL                COMMENT '知识库ID',
  `mount_user`  bigint   NOT NULL                COMMENT '挂载操作人',
  `mount_time`  datetime DEFAULT CURRENT_TIMESTAMP COMMENT '挂载时间',
  `del_flag`    char(1)  DEFAULT '0'             COMMENT '删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_kb` (`project_id`, `kb_id`, `del_flag`),
  KEY `idx_kb_id` (`kb_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目知识库挂载关系表';
```

**表关系说明：**

- `rag_knowledge_base` 1:N `rag_knowledge_file`：一个知识库包含多个文件；
- `rag_knowledge_base` 1:N `project_knowledge_base_mount`：可被多个项目挂载；
- `bid_project` 1:N `project_knowledge_base_mount`：一个项目可挂载多个知识库；
- `rag_knowledge_file` 1:N `rag_vector_task`：文件解析/向量化产生异步任务；
- `rag_capacity` 按 tenant/user 维度独立统计，与上传/删除联动。

### 2.2 修改表 <span style="color:yellow">（修改）</span>

本次 **不修改** 已有业务表结构。`bid_knowledge_item` 保持现状，案例库/行业标准库语义检索通过 RAG 检索服务间接引用，不在条目表增加向量字段。

**说明**：若后续需将行业标准 PDF 自动同步至 RAG 库，可在二期增加 `bid_knowledge_item.rag_file_id` 外键，本次不做。

---

## 3. 后端设计

### 3.1 RAG 知识库模块 <span style="color:red">（新增）</span>

#### 3.1.1 类清单

| 类型 | 类名 | 路径 | 职责 |
|------|------|------|------|
| Controller | RagKnowledgeController | `ruoyi-admin/.../knowledge/RagKnowledgeController.java` | 知识库 CRUD、容量、语义检索 HTTP 入口 |
| Service | IRagKnowledgeService | `ruoyi-system/.../service/IRagKnowledgeService.java` | 知识库业务接口 |
| ServiceImpl | RagKnowledgeServiceImpl | `ruoyi-system/.../service/impl/RagKnowledgeServiceImpl.java` | 知识库 CRUD、Milvus 集合、检索编排 |
| Mapper | RagKnowledgeBaseMapper | `ruoyi-system/.../mapper/RagKnowledgeBaseMapper.java` | 知识库主表数据访问 |
| Mapper | RagKnowledgeFileMapper | `ruoyi-system/.../mapper/RagKnowledgeFileMapper.java` | 知识库文件表数据访问 |
| Mapper | RagCapacityMapper | `ruoyi-system/.../mapper/RagCapacityMapper.java` | 容量表数据访问 |
| Entity | RagKnowledgeBase | `ruoyi-system/.../domain/RagKnowledgeBase.java` | 知识库实体 |
| Entity | RagKnowledgeFile | `ruoyi-system/.../domain/RagKnowledgeFile.java` | 知识库文件实体 |
| Entity | RagCapacity | `ruoyi-system/.../domain/RagCapacity.java` | 容量实体 |
| DTO | RagKbCreateRequest | `ruoyi-system/.../domain/dto/` | 创建/编辑请求 |
| VO | SearchResultVO | `ruoyi-system/.../domain/vo/SearchResultVO.java` | 语义检索结果 |
| Component | MilvusClient | `ruoyi-system/.../component/MilvusClient.java` | Milvus 向量引擎封装 |
| Component | MinioStorageService | `ruoyi-system/.../component/MinioStorageService.java` | MinIO 文件存储封装 |

**相似类**：无完全可复用类。`KnowledgeController` 管理结构化条目，数据模型与 RAG 文件向量模式不同，**不可复用**。

#### 3.1.2 接口定义

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | `/rag/knowledge-base` | 知识库列表（支持 attr 筛选） |
| POST | `/rag/knowledge-base` | 创建知识库 |
| PUT | `/rag/knowledge-base/{id}` | 编辑知识库 |
| DELETE | `/rag/knowledge-base/{id}` | 删除知识库（同步删文件、向量、Milvus 集合） |
| GET | `/rag/capacity` | 查询当前用户/租户容量 |
| POST | `/rag/files/upload` | 上传文件到指定知识库 |
| GET | `/rag/files` | 文件列表（kbId 必填） |
| DELETE | `/rag/files/{fileId}` | 删除文件 |
| POST | `/rag/files/{fileId}/reparse` | 重新解析 |
| GET | `/rag/search` | 单库语义检索 |
| POST | `/rag/kb/mcp/search` | MCP 向量检索（get_file_by_rag） |

#### 3.1.3 核心业务流程

**createKnowledgeBase（创建知识库）**

```
1. 校验名称、属性必填
2. 校验权限（全局库仅管理员可创建）
3. 校验同用户下名称唯一
4. 生成雪花 ID
5. 写入 rag_knowledge_base
6. 注册 Milvus 向量集合（collection_name 与 kb_id 关联）
7. 返回知识库信息
```

**deleteKnowledgeBase（删除知识库）**

```
1. 校验知识库存在及操作权限
2. 查询下属全部文件
3. 逐个删除 MinIO 对象与 Milvus 向量
4. 逻辑删除 rag_knowledge_file 记录
5. 删除 Milvus 集合
6. 逻辑删除 rag_knowledge_base
7. 释放已占用容量
8. 清理 project_knowledge_base_mount 挂载关系
```

**semanticSearch（语义检索）**

```
1. 校验关键词非空
2. 校验目标知识库存在且已向量化
3. 将关键词向量化
4. 在 Milvus 指定集合内检索 Top 5 片段
5. 关联 rag_knowledge_file 补全来源文件名
6. 组装 SearchResultVO 列表返回
```

**searchByProjectMount（项目级检索，供 AI/MCP 使用）**

```
1. 根据 project_id 查询已挂载 kb_id 列表
2. 挂载列表为空则返回空结果
3. 在多个 Milvus 集合内并行检索
4. 按相关度合并排序取 Top 5
5. 返回片段及 fileId 列表
```

#### 3.1.4 复用组件

| 组件 | 状态 | 用途 |
|------|------|------|
| BaseController / AjaxResult | **（引用）** | 统一响应 |
| SecurityUtils.getUserId() | **（引用）** | 当前用户 |
| KnowledgeServiceImpl.generateId 模式 | **（引用）** | 雪花 ID 生成策略 |

### 3.2 向量化任务模块 <span style="color:red">（新增）</span>

#### 3.2.1 类清单

| 类型 | 类名 | 职责 |
|------|------|------|
| Service | IVectorTaskService | 向量化任务接口 |
| ServiceImpl | VectorTaskServiceImpl | 解析、分块、Embedding、写入 Milvus |
| Mapper | RagVectorTaskMapper | 任务表 CRUD |
| Entity | RagVectorTask | 任务实体 |
| Component | EmbeddingService | 文本向量化（调用 Embedding API） |
| Component | DocumentParserService | 多格式文件解析（MD/PDF/DOCX 等） |

**相似类**：无。`KnowledgeServiceImpl` 仅处理结构化条目，不涉及文件解析与向量写入，**不可复用**。

**新增理由**：RAG 核心链路（解析→分块→向量化）为独立异步流水线，必须与知识库 CRUD 解耦，便于重试与状态追踪。

#### 3.2.2 核心业务流程

**uploadFile（上传文件）**

```
1. 校验知识库存在及操作权限
2. 校验文件格式在白名单内
3. 校验容量未超限（100% 阻断）
4. 上传原始文件至 MinIO
5. 写入 rag_knowledge_file（parse_status=0, vector_status=0）
6. 投递 rag_vector_task 异步任务
7. 返回 fileId
```

**executeParseTask（异步执行）**

```
1. 更新任务状态为进行中
2. 从 MinIO 读取文件内容
3. 按格式解析文本内容
4. 解析失败：标记 parse_status=3，记录 parse_error，任务结束
5. 解析成功：文本分块
6. 逐块生成 Embedding 向量
7. 批量写入 Milvus
8. 更新 vector_count、chunks、parse_status=2、vector_status=2
9. 累加 rag_knowledge_base 统计字段与 rag_capacity 已用容量
10. 更新任务状态为成功
```

**reparseFile（重新解析）**

```
1. 校验文件 parse_status=3 或 vector_status=3
2. 清理已有 Milvus 向量（若有）
3. 重置文件状态为待解析
4. 重新投递异步任务
```

#### 3.2.3 影响分析

- 调用方：`RagKnowledgeController.uploadFile`、`RagKnowledgeController.reparseFile`；
- 正确性保障：任务状态机单向流转；失败保留 error_msg 供前端展示；重解析先清向量再重跑；
- 影响范围：仅 RAG 文件，不影响知识子库条目。

### 3.3 项目挂载模块 <span style="color:red">（新增）</span>

#### 3.3.1 类清单

| 类型 | 类名 | 路径 | 职责 |
|------|------|------|------|
| Controller | ProjectMountController | `ruoyi-admin/.../knowledge/ProjectMountController.java` | 挂载 HTTP 入口 |
| Service | IProjectMountService | `ruoyi-system/.../service/IProjectMountService.java` | 挂载业务接口 |
| ServiceImpl | ProjectMountServiceImpl | `ruoyi-system/.../service/impl/ProjectMountServiceImpl.java` | 挂载/卸载逻辑 |
| Mapper | ProjectKnowledgeBaseMountMapper | `ruoyi-system/.../mapper/` | 挂载关系 CRUD |
| Entity | ProjectKnowledgeBaseMount | `ruoyi-system/.../domain/` | 挂载实体 |
| VO | MountVO | `ruoyi-system/.../domain/vo/` | 已挂载列表展示 |

**相似类**：`BidProjectMemberMapper` 管理项目成员关系，业务语义不同（成员 vs 知识库），**不可复用**。

#### 3.3.2 接口定义

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | `/project/mount/list` | 已挂载列表（projectId 必填） |
| GET | `/project/mount/available` | 可挂载列表（全局+个人+可用项目库） |
| POST | `/project/mount` | 挂载知识库 |
| DELETE | `/project/mount` | 解除挂载（projectId + kbId） |

#### 3.3.3 核心业务流程

**mount（挂载）**

```
1. 校验 project_id、kb_id 必填
2. 校验项目存在（引用 BidProjectMapper）
3. 校验知识库存在且当前用户可见
4. 校验未重复挂载
5. 写入 project_knowledge_base_mount
6. rag_knowledge_base.mount_count 加 1
7. 返回成功
```

**unmount（解除挂载）**

```
1. 校验挂载关系存在
2. 逻辑删除挂载记录
3. mount_count 减 1
4. 后续 AI 检索不再包含该库
```

#### 3.3.4 影响分析

- 调用方：前端 `mount/index.vue`、AI 助手 `searchByProjectMount`；
- 卸载不影响知识库本身数据，仅切断项目与库的关联；
- `AiRagContextServiceImpl` 依赖挂载关系限定检索范围。

### 3.4 AI 助手 RAG 增强 <span style="color:yellow">（修改）</span>

#### 3.4.1 修改类

| 类名 | 状态 | 职责 |
|------|------|------|
| IAiRagContextService | **（引用）** | RAG 上下文检索接口，签名不变 |
| AiRagContextServiceImpl | <span style="color:yellow">（修改）</span> | 实现切换为向量语义检索 |
| AiAssistantOrchestratorServiceImpl | **（引用）** | 对话编排，调用 ragContextService |

#### 3.4.2 为什么不能复用现有实现

现有 `AiRagContextServiceImpl.searchSnippets` 调用 `knowledgeService.searchKnowledge` 做 **SQL LIKE 关键词匹配**，无法满足自然语言语义检索需求，且无法按项目挂载范围限定知识库。

#### 3.4.3 修改方案

**searchSnippets（修改）**

```
1. 接收 projectId、keywords
2. 调用 IRagKnowledgeService.searchByProjectMount
3. 将 SearchResultVO 转为 snippet 文本列表
4. 每条 snippet 截断至 500 字符避免上下文溢出
5. 无挂载或无结果时返回空列表（不降级关键词检索，避免混淆两种模式）
```

#### 3.4.4 影响分析

- 调用方：`AiAssistantOrchestratorServiceImpl` 在对话前注入 RAG 上下文；
- 正确性：项目未挂载知识库时 AI 回答不含 RAG 引用，行为符合预期；
- 影响范围：仅 AI 助手对话链路，不影响知识子库关键词查询。

### 3.5 知识子库语义检索增强 <span style="color:yellow">（修改）</span>

#### 3.5.1 修改类

| 类名 | 状态 | 说明 |
|------|------|------|
| KnowledgeController | **（引用）** | 新增语义检索端点 |
| KnowledgeServiceImpl | **（引用）** | 新增语义检索编排方法 |
| IRagKnowledgeService | **（引用）** | 底层检索能力 |

#### 3.5.2 新增接口

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | `/knowledge/semantic-search` | 案例库/行业标准库语义检索 |

**业务流程：**

```
1. 接收 keyword、itemType（CASE/STANDARD）
2. 根据 itemType 确定检索范围（关联行业标准库向量或案例关联文件）
3. 调用 IRagKnowledgeService 执行语义检索
4. 返回 SearchResultVO 列表供前端抽屉展示
```

**为什么不复用 `/knowledge/search`**：现有接口为 SQL 关键词匹配，返回 `BidKnowledgeItem` 全量对象；语义检索返回片段+相关度+来源文件，数据结构不同，宜独立端点。

---

## 4. 前端设计

### 4.1 RAG 知识库页面 <span style="color:yellow">（修改）</span>

**页面路径**：`src/front/src/views/knowledge/rag/index.vue`（引用，已有双 Tab 结构）

**修改范围**：将 Mock 替换为真实 API，组件结构保持不变。

| 组件 | 状态 | 修改内容 |
|------|------|----------|
| KbManageTab.vue | <span style="color:yellow">（修改）</span> | 对接列表/创建/编辑/删除 API；容量条读 `/rag/capacity` |
| KbFileTab.vue | <span style="color:yellow">（修改）</span> | 对接上传/列表/删除/重解析；轮询解析状态 |
| CreateKbDialog.vue | **（引用）** | 表单提交改调 create API |
| EditKbDialog.vue | **（引用）** | 表单提交改调 update API |
| RagSearchDrawer.vue | **（引用）** | 数据源改调 `/rag/search` |
| CapacityBar.vue | **（引用）** | 接收 capacity API 数据 |
| KbAttrTag.vue / KbIcon.vue 等 | **（引用）** | 无改动 |

**业务流程（KbManageTab）**：

```
1. 页面加载：请求知识库列表与容量信息
2. 创建：弹窗填写 → 提交 → 刷新列表
3. 删除：二次确认 → 提交 → 刷新列表
4. 点击库名：触发 goto-file 事件切换文件 Tab
```

**业务流程（KbFileTab）**：

```
1. 选择知识库：加载文件列表
2. 上传：校验格式与容量 → multipart 上传 → 列表展示解析/向量化状态
3. 状态轮询：解析中/向量化中的文件定时刷新状态
4. 语义检索：输入自然语言 → 打开 RagSearchDrawer 展示结果
5. 重新解析：仅失败文件可操作
```

### 4.2 项目知识挂载页面 <span style="color:yellow">（修改）</span>

**页面路径**：`src/front/src/views/knowledge/mount/index.vue`

| 修改项 | 说明 |
|--------|------|
| 数据源 | 由 `mock/rag.js` 改为 `/project/mount/list` 与 `/project/mount/available` |
| 项目选择 | 对接 `bid_project` 列表 API（引用招投标项目模块） |
| 挂载/卸载 | 调用 POST/DELETE `/project/mount` |

**业务流程**：

```
1. 选择当前投标项目
2. 加载已挂载与可挂载列表
3. 挂载：提交 → Toast 成功 → 刷新双列表
4. 解除挂载：确认 → 提交 → Toast 提示 AI 状态已同步
```

### 4.3 知识子库语义检索 <span style="color:yellow">（修改）</span>

| 组件 | 修改内容 |
|------|----------|
| CaseTab.vue | 语义检索按钮改调 `/knowledge/semantic-search?itemType=CASE` |
| StandardTab.vue | 语义检索按钮改调 `/knowledge/semantic-search?itemType=STANDARD` |
| RagSearchDrawer.vue | **（引用）** | 复用 RAG 模块抽屉组件展示结果 |

### 4.4 API 文件 <span style="color:red">（新增）</span>

**路径**：`src/front/src/api/knowledge/ragApi.js`

```javascript
import request from '@/utils/request'

export const ragApi = {
  listKnowledgeBases: (params) => request.get('/rag/knowledge-base', { params }),
  createKnowledgeBase: (data) => request.post('/rag/knowledge-base', data),
  updateKnowledgeBase: (id, data) => request.put(`/rag/knowledge-base/${id}`, data),
  deleteKnowledgeBase: (id) => request.delete(`/rag/knowledge-base/${id}`),
  getCapacity: () => request.get('/rag/capacity'),
  uploadFile: (kbId, formData) => request.post('/rag/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    params: { kbId }
  }),
  listFiles: (params) => request.get('/rag/files', { params }),
  deleteFile: (fileId) => request.delete(`/rag/files/${fileId}`),
  reparseFile: (fileId) => request.post(`/rag/files/${fileId}/reparse`),
  semanticSearch: (params) => request.get('/rag/search', { params }),
  listMounted: (projectId) => request.get('/project/mount/list', { params: { projectId } }),
  listAvailable: (projectId) => request.get('/project/mount/available', { params: { projectId } }),
  mount: (data) => request.post('/project/mount', data),
  unmount: (data) => request.delete('/project/mount', { data }),
  semanticSearchKnowledge: (params) => request.get('/knowledge/semantic-search', { params })
}
```

**相似文件**：`src/front/src/api/knowledge/index.js`（引用）管理知识子库，路径前缀 `/knowledge`，职责不同，**独立新建 ragApi.js**。

### 4.5 路由与菜单 <span style="color:yellow">（修改）</span>

| 文件 | 状态 | 说明 |
|------|------|------|
| router/index.js | **（引用）** | `/knowledge/rag`、`/knowledge/mount` 路由已存在 |
| knowledge/index.vue | **（引用）** | 五菜单侧栏已配置，无需结构调整 |

---

## 5. 接口示例

### 5.1 创建知识库

```
POST /rag/knowledge-base
{
  "name": "招投标法规知识库",
  "description": "政府采购与招投标法规",
  "attr": "global",
  "icon": "📚",
  "iconColor": "#4a7fc1"
}

响应：{"code": 200, "data": {"id": "321589558851883008"}}
```

### 5.2 上传文件

```
POST /rag/files/upload?kbId=321589558851883008
Content-Type: multipart/form-data
file: 政府采购法实施条例.pdf

响应：{"code": 200, "data": {"fileId": "321589564967178240", "message": "上传成功，正在解析"}}
```

### 5.3 语义检索

```
GET /rag/search?kbId=321589558851883008&keyword=等保三级身份鉴别要求&topK=5

响应：{"code": 200, "data": [
  {"title": "身份鉴别要求", "snippet": "...", "sourceFileName": "GB/T 22239-2019.pdf", "score": 0.95, "fileId": "321589564967178240"}
]}
```

### 5.4 项目挂载

```
POST /project/mount
{"projectId": "317548345614094336", "kbId": "321589558851883008"}

响应：{"code": 200, "msg": "挂载成功"}
```

### 5.5 MCP 检索（get_file_by_rag）

```
POST /rag/kb/mcp/search
{"keywords": "政府采购 程序", "projectId": "317548345614094336", "mode": "broad"}

响应：{"fileIds": ["321589564967178240"], "items": [{"fileId": "...", "score": 0.89}]}
```

---

## 6. 测试

### 6.1 自动化集成测试（Chrome DevTools）

**路径**：`tests/rag-knowledge.spec.js`

**测试内容**：

- RAG 知识库：创建库、上传文件、查看状态、语义检索抽屉
- 项目挂载：挂载/解除挂载、列表联动
- 案例库语义检索：输入自然语言、抽屉展示结果

### 6.2 自动化接口测试（Pytest）

**路径**：`pytest/test_rag_knowledge.py`

**测试内容**：

- 知识库 CRUD 与权限校验
- 文件上传格式校验、容量阻断
- 挂载去重、卸载后 MCP 检索范围变化
- 语义检索空关键词 400 响应

**执行**：`pytest pytest/test_rag_knowledge.py`

### 6.3 人工业务测试

| 场景 | 验证点 |
|------|--------|
| 创建全局知识库 | Milvus 集合创建成功，列表展示 |
| PDF 上传向量化 | 状态流转 待解析→成功，向量数>0 |
| 解析失败重试 | 重新解析后状态恢复 |
| 项目挂载 + AI 对话 | 回答含法规依据片段 |
| 容量 100% | 上传被阻断并提示 |

---

## 7. 开发任务

| 任务 | 优先级 | 依赖 |
|------|--------|------|
| 执行 RAG 五表 DDL | P0 | — |
| MinIO + Milvus 配置与连通 | P0 | 基础设施 |
| RagKnowledgeController + Service + Mapper | P0 | DDL |
| VectorTaskService 异步流水线 | P0 | MinIO/Milvus |
| ProjectMountController + Service | P0 | DDL |
| 修改 AiRagContextServiceImpl | P0 | RAG Service |
| 新增 ragApi.js，改造 RAG/挂载页面 | P0 | 后端接口 |
| 案例库/标准库语义检索改造 | P1 | RAG Service |
| MCP search 端点联调 | P1 | RAG Service |
| 接口测试 + 页面测试 | P0 | 全部 |

---

## 8. 附录

### 8.1 状态枚举

| 字段 | 值 | 含义 |
|------|-----|------|
| parse_status / vector_status | 0 | 待处理 |
| | 1 | 进行中 |
| | 2 | 成功 |
| | 3 | 失败 |
| rag_knowledge_base.attr | global | 全局库 |
| | project | 项目库 |
| | personal | 个人库 |

### 8.2 支持文件格式

MD、TXT、DOC、DOCX、PDF、XLS、XLSX、CSV、PPT、PPTX、HTML、JSON、YAML、XML

### 8.3 容量规则

- 默认租户容量 5GB；
- 使用率 ≥80% 页面警告；
- 100% 阻断新上传；
- 删除文件/库释放容量。

### 8.4 Milvus 集合命名

格式：`rag_kb_{kbId}`，与 `rag_knowledge_base.collection_name` 一致，删除库时同步 drop collection。

### 8.5 权限矩阵（摘要）

| 角色 | 创建全局库 | 创建个人库 | 挂载 | 语义检索 |
|------|-----------|-----------|------|----------|
| 系统管理员 | ✓ | ✓ | ✓ | ✓ |
| 项目经理 | ✗ | ✓ | ✓ | ✓ |
| 投标专员 | ✗ | ✗ | ✗ | ✓（已挂载库） |

---

*文档版本：v1.0 | 创建日期：2026-06-08 | 需求ID：321335018248425472 | 业务范围：RAG知识库*
