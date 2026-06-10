# [接口文档] RAG知识库

> 路由前缀：`/rag`、`/project/mount`、`/knowledge/semantic-search`  
> 认证：JWT（与 `/knowledge/**` 一致）

---

## 一、RAG 知识库管理 `/rag/knowledge-base`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 知识库列表 | GET | `/rag/knowledge-base?attr=` | attr 可选：global/project/personal |
| 知识库详情 | GET | `/rag/knowledge-base/{id}` | |
| 创建知识库 | POST | `/rag/knowledge-base` | Body: RagKbCreateRequest |
| 编辑知识库 | PUT | `/rag/knowledge-base` | Body 含 id |
| 删除知识库 | DELETE | `/rag/knowledge-base/{id}` | 同步删文件、向量、Milvus 集合 |

**RagKbCreateRequest 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 编辑时必填 |
| name | String | 知识库名称（必填） |
| description | String | 描述 |
| attr | String | global / project / personal |
| icon | String | 图标 emoji，默认 📚 |
| iconColor | String | 图标颜色，默认 #8a5fc8 |
| projectId | Long | 项目属性库关联项目 ID |

---

## 二、容量查询 `/rag/capacity`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 查询容量 | GET | `/rag/capacity` | 返回当前用户容量使用情况 |

**RagCapacityVO 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| totalCapacity | Long | 总容量（字节，默认 5GB） |
| usedCapacity | Long | 已用容量 |
| usagePercent | Double | 使用率百分比 |
| warning | Boolean | ≥80% 为 true |

---

## 三、知识文件管理 `/rag/files`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 上传文件 | POST | `/rag/files/upload?kbId=` | multipart/form-data，字段 file |
| 文件列表 | GET | `/rag/files?kbId=` | kbId 必填 |
| 删除文件 | DELETE | `/rag/files/{fileId}` | 同步删 MinIO 与 Milvus 向量 |
| 重新解析 | POST | `/rag/files/{fileId}/reparse` | 仅失败文件可用 |

**RagKnowledgeFile 核心字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键（响应建议 String） |
| kbId | Long | 知识库 ID |
| fileName | String | 文件名 |
| fileType | String | 文件类型 |
| fileSize | Long | 大小（字节） |
| parseStatus | Integer | 0待/1中/2成功/3失败 |
| vectorStatus | Integer | 0待/1中/2成功/3失败 |
| vectorCount | Integer | 向量数 |
| chunks | Integer | 分块数 |

**支持格式：** MD、TXT、DOC、DOCX、PDF、XLS、XLSX、CSV、PPT、PPTX、HTML、JSON、YAML、XML

---

## 四、语义检索 `/rag/search`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 单库/项目检索 | GET | `/rag/search` | 见下方参数 |

**Query 参数：**

| 参数 | 必填 | 说明 |
|------|------|------|
| keyword 或 query | 是 | 自然语言检索词（二选一） |
| kbId | 否 | 单库检索时必填 |
| projectId | 否 | 项目级检索（已挂载库集合） |
| topK | 否 | 默认 5 |
| threshold | 否 | 相似度阈值 |

**SearchResultVO 响应字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| content | String | 片段内容 |
| snippet | String | 摘要 |
| fileName | String | 来源文件名 |
| fileId | String | 来源文件 ID |
| score | Double | 相关度 0~1 |

---

## 五、MCP 向量检索 `/rag/kb/mcp/search`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| MCP 检索 | POST | `/rag/kb/mcp/search` | 供 get_file_by_rag 调用 |

**RagMcpSearchRequest Body：**

| 字段 | 类型 | 说明 |
|------|------|------|
| keywords | String/Array | 检索关键词 |
| projectId | String | 项目 ID，查挂载库 |
| kbIds | Array | 显式指定知识库（优先级高于 projectId） |
| mode | String | precise（默认）/ broad |

**RagMcpSearchResponse：**

```json
{
  "fileIds": ["321589564967178240"],
  "items": [
    { "fileId": "321589564967178240", "kbId": "321589558851883008", "score": 0.89, "snippet": "..." }
  ]
}
```

> fileId 为 rag_knowledge_file 主键，不可用于 project_file 的 get_file_by_id。

---

## 六、项目知识挂载 `/project/mount`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 已挂载列表 | GET | `/project/mount/list?projectId=` | |
| 可挂载列表 | GET | `/project/mount/available?projectId=` | 全局+项目库 |
| 挂载 | POST | `/project/mount` | Body: { projectId, kbId } |
| 解除挂载 | DELETE | `/project/mount` | Query 或 Body: projectId + kbId，或 id（挂载记录 ID） |

**限制：** 每项目最多挂载 3 个知识库；个人库不可挂载。

---

## 七、知识子库语义检索 `/knowledge/semantic-search`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 语义检索 | GET | `/knowledge/semantic-search` | 案例库/行业标准库 |

**Query 参数：**

| 参数 | 必填 | 说明 |
|------|------|------|
| keyword | 是 | 自然语言检索词 |
| itemType | 是 | CASE（案例库）/ STANDARD（行业标准库） |

---

## 八、配置项（application.yml）

```yaml
rag:
  milvus:
    enabled: true
    host: 127.0.0.1
    port: 19530
  embedding:
    url:          # 可选，HTTP Embedding 服务地址
    dimension: 1024
  minio:
    enabled: false  # false 时使用本地 ${ruoyi.profile}/rag/ 存储
    endpoint:
    bucket: rag
    access-key:
    secret-key:
```

---

*文档版本：v1.0 | 创建日期：2026-06-08*
