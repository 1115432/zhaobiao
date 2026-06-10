# RAG 知识库功能 Demo

## 一、功能概述

RAG（检索增强生成）知识库功能，支持用户创建知识库、上传文档、向量化存储，并在 AI 对话中引用知识库内容进行语义检索。同时通过 MCP 接口暴露 `get_file_by_rag` 工具，供 Agent 在执行任务时自动检索相关知识。

---

## 二、代码格式

本 Demo 采用 Spring Boot 后端 + Vue 3 前端架构，MCP 工具为 Node.js 实现。

### 目录结构

```
RAG知识库Demo/
├── backend/
│   ├── controller/                 # Spring MVC 控制层
│   │   ├── RagKbController.java        # 知识库 CRUD + MCP 检索接口
│   │   ├── RagFileController.java      # 文件上传/删除/重解析
│   │   └── ProjectKbMountController.java  # 项目挂载知识库
│   ├── service/                    # 业务逻辑层（接口 + 实现）
│   │   ├── RagKbService.java
│   │   ├── RagKbServiceImpl.java       # 知识库管理 + MCP 向量检索核心逻辑
│   │   ├── RagFileService.java
│   │   ├── RagFileServiceImpl.java     # 文件解析 + 向量化写入 Milvus
│   │   ├── MilvusService.java
│   │   ├── MilvusServiceImpl.java      # Milvus REST API 封装
│   │   ├── ProjectKbMountService.java
│   │   └── ProjectKbMountServiceImpl.java  # 项目挂载管理
│   ├── dao/                        # 数据访问层（接口 + 实现，JDBC）
│   │   ├── RagKbDao.java / RagKbDaoImpl.java
│   │   ├── RagFileDao.java / RagFileDaoImpl.java
│   │   ├── RagVectorTaskDao.java / RagVectorTaskDaoImpl.java
│   │   └── ProjectKbMountDao.java / ProjectKbMountDaoImpl.java
│   ├── entity/                     # 实体类（映射数据库表）
│   │   ├── RagKnowledgeBase.java
│   │   ├── RagKnowledgeFile.java
│   │   ├── RagVectorTask.java
│   │   ├── RagCapacity.java
│   │   └── ProjectKbMount.java
│   ├── dto/
│   │   ├── request/                # 请求 DTO
│   │   └── response/               # 响应 DTO
│   └── RagSearchPlaceholderResolver.java  # 提示词占位符 {rag_search} 解析
├── frontend/
│   ├── api/
│   │   ├── ragKbApi.js             # 知识库 + 文件管理 API 封装（axios）
│   │   └── projectKbMountApi.js    # 项目挂载 API 封装
│   └── views/
│       └── knowledge-base-index.vue  # 知识库管理页面（Vue 3 + Element Plus）
├── mcp/
│   └── file-processor.js           # MCP 工具：get_file_by_rag 实现（Node.js）
├── ddl.sql                         # 数据库建表语句
└── README.md                       # 本文档
```

---

## 三、使用说明

### 3.1 后端接口

#### 知识库管理（`/api/rag/kb`）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/rag/kb` | 创建知识库 |
| PUT | `/api/rag/kb/{id}` | 更新知识库（含属性切换） |
| DELETE | `/api/rag/kb/{id}` | 删除知识库（同步清理 Milvus Collection） |
| GET | `/api/rag/kb/list` | 获取当前用户知识库列表 |
| GET | `/api/rag/kb/{id}` | 获取知识库详情 |
| GET | `/api/rag/kb/capacity` | 获取用户容量信息 |
| **POST** | **`/api/rag/kb/mcp/search`** | **MCP 向量检索（`get_file_by_rag`）** |

#### 文件管理（`/api/rag/file`）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/rag/file/upload` | 上传文件（multipart，支持多格式） |
| DELETE | `/api/rag/file/{id}` | 删除文件（同步清理向量） |
| GET | `/api/rag/file/list` | 获取知识库文件列表 |
| POST | `/api/rag/file/{id}/reparse` | 重新解析失败文件 |

#### 项目挂载（`/api/project/kb-mount`）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/project/kb-mount/list` | 查询已挂载知识库列表 |
| GET | `/api/project/kb-mount/available` | 查询可挂载知识库（attr=global/project） |
| POST | `/api/project/kb-mount` | 挂载知识库（上限 3 个） |
| DELETE | `/api/project/kb-mount/{id}` | 解除挂载 |

### 3.2 MCP 工具：`get_file_by_rag`

通过 `process_mcp_request` 调用，mcp_type 为 `file`，action 为 `get_file_by_rag`：

```json
{
  "mcp_type": "file",
  "action": "get_file_by_rag",
  "params": {
    "keywords": "RAG知识库 向量检索",
    "project_id": "192238098231091200",
    "mode": "broad"
  }
}
```

**参数说明：**

| 参数 | 必填 | 说明 |
|------|------|------|
| `keywords` | 是 | 关键词，字符串（空格/逗号分隔）或数组 |
| `project_id` | 是 | 项目ID，后端自动查挂载知识库 |
| `kb_ids` | 否 | 显式指定知识库ID（优先级高于 project_id） |
| `mode` | 否 | `precise`（默认）或 `broad`（宽泛） |

**返回示例：**

```json
{
  "fileIds": ["294485718776246272", "288677902035546112"],
  "items": [
    {
      "fileId": "294485718776246272",
      "kbId": "123456789",
      "score": 0.87,
      "snippet": "命中的文本片段内容..."
    }
  ]
}
```

> ⚠️ 注意：返回的 `fileId` 是 `rag_knowledge_file` 表的主键，与 `project_file_repository` 的 ID 体系不同，**不可用于 `get_file_by_id`**。

### 3.3 前端使用

```javascript
import { ragKbApi } from '@/api/ragKbApi'
import { projectKbMountApi } from '@/api/projectKbMountApi'

// 获取知识库列表
const kbList = await ragKbApi.list()

// 上传文件
const fd = new FormData()
fd.append('file', file)
await ragKbApi.uploadFile(kbId, fd)

// 项目挂载知识库
await projectKbMountApi.mount({ projectId, kbId })
```

---

## 四、DDL 说明

见 `ddl.sql`，包含以下 5 张表：

| 表名 | 说明 |
|------|------|
| `rag_knowledge_base` | 知识库主表，含 Milvus Collection 映射字段和 attr 属性 |
| `rag_knowledge_file` | 知识库文件表，含解析状态和向量状态 |
| `rag_capacity` | 容量配置表（租户/用户共用，优先级：租户 > 用户 > 默认100MB） |
| `rag_vector_task` | 向量异步任务表（当前版本同步执行，备用） |
| `project_knowledge_base_mount` | 项目-知识库挂载关系（每项目上限 3 个） |

---

## 五、注意事项

1. **ID 精度问题**：所有雪花算法 ID 在 Java 实体类中使用 `@JsonFormat(shape = STRING)` 序列化为字符串，前端统一用字符串处理，避免 JavaScript `Number.MAX_SAFE_INTEGER` 溢出。

2. **Milvus 配置**：`MilvusServiceImpl` 通过 REST API 与 Milvus 交互，默认地址为 `192.168.10.205:19530`，通过 `spring.ai.milvus.client.host` 和 `.port` 配置。

3. **知识库属性（attr）**：
   - `personal`：仅本人可见，不可挂载
   - `project`：可被项目挂载（需先解除挂载才能切换为 personal 或删除）
   - `global`：全平台可见，仅管理员（userType=0）可创建/修改

4. **文件格式支持**：MD、TXT、DOC、DOCX、PDF、XLS、XLSX、CSV、PPT、PPTX、HTML、HTM、JSON、YAML、XML，单文件上限 20MB。

5. **容量校验**：上传前前后端双重校验，超 70% 显示警告，超 100% 禁止上传。

6. **集合命名规则**：
   - 全局库：`rag_global_{kbId}`
   - 项目库：`rag_project_{tenantId}_{kbId}`
   - 个人库：`rag_user_{userId}_{kbId}`

7. **MCP 检索注意**：`precise` 模式 topK=4，threshold=0.55；`broad` 模式 topK=8，threshold=0.35；每次最多返回 5 个 fileId。

8. **占位符 `{rag_search}`**：在提示词模板中使用，`RagSearchPlaceholderResolver` 会检查项目是否挂载知识库，若挂载则自动注入 RAG 检索引导文本。

9. **对话侧 RAG 去重**：同一知识库可能存在多条 `ai_chat_session_config` 记录（configType=rag），前端展示时需按 kbId 聚合去重，操作时批量处理同一 kbId 的全部配置 ID。

---

## 六、抽取来源及范围

| 工程 | 路径 | 说明 |
|------|------|------|
| manager | `adapter/web/Rag*.java` | Controller 层 |
| manager | `adapter/web/ProjectKbMountController.java` | 项目挂载 Controller |
| manager | `server/service/Rag*` | Service 接口和实现 |
| manager | `server/service/MilvusService*` | Milvus 封装 |
| manager | `server/service/ProjectKbMount*` | 项目挂载 Service |
| manager | `server/dao/Rag*` | DAO 层 |
| manager | `server/entity/Rag*` | 实体类 |
| manager | `server/dto/request/Rag*` | 请求 DTO |
| manager | `server/dto/response/Rag*` | 响应 DTO |
| manager | `ai/template/resolver/RagSearchPlaceholderResolver.java` | 提示词占位符解析 |
| business-front | `src/api/ragKbApi.js` | 知识库 API |
| business-front | `src/api/projectKbMountApi.js` | 挂载 API |
| business-front | `src/views/knowledge-base/index.vue` | 知识库管理页面 |
| plugins/singulo-client | `mcp/agent-manager/lib/file-processor.js` | MCP `get_file_by_rag` 工具 |
| 数据库 | singulo-dev | rag_knowledge_base / rag_knowledge_file / rag_capacity / rag_vector_task / project_knowledge_base_mount |

> 敏感信息（账号、密码、连接字符串等）已全部移除，请参考项目配置文件自行替换。
