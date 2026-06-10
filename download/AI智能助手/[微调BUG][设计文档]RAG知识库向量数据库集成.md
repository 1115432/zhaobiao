# [微调BUG][设计文档]RAG知识库向量数据库集成

## BUG来源

BUG ID: 322648747942563840

## BUG要求（10项）

1. ollama地址：182.150.117.139:11434
2. 模型：bge-m3:latest
3. 维度：1024
4. 向量数据库：182.150.117.139:19530
5. 数据库：default
6. collection名按项目需求自取
7. 支持excel、word、txt、pdf、md、docx、html、json
8. 显示是否向量化成功
9. AI对话、招标文件解析、投标文件生成时加载向量数据库
10. 文档入库在RAG知识库板块，入库后需在项目挂载处挂载，再在AI对话/解析/生成时加载

## 现状分析

| # | 要求 | 现状 | 差距 |
|---|------|------|------|
| 1 | ollama地址 | `EmbeddingService.ollamaBaseUrl`默认值`http://182.150.117.139:11434` | ✅已满足 |
| 2 | 模型 | `EmbeddingService.ollamaModel`默认值`bge-m3:latest` | ✅已满足 |
| 3 | 维度1024 | `EmbeddingService.dimension`默认1024，`RagKnowledgeBase.embeddingDimension`默认1024 | ✅已满足 |
| 4 | 向量数据库地址 | `MilvusClient.milvusHost`默认127.0.0.1，需改为182.150.117.139 | ❌需修改默认值 |
| 5 | 数据库default | Milvus REST API v2无db参数，使用默认default | ✅已满足 |
| 6 | collection名 | `ensureCollectionName`生成`rag_user_{userId}_{kbId}` | ✅已满足 |
| 7 | 文件格式支持 | `DocumentParserService`需确认支持列表 | ⚠️需确认 |
| 8 | 显示向量化成功 | 前端`FileStatusTag`+`VECTOR_STATUS_MAP`已有4态展示 | ✅已满足 |
| 9 | AI对话/解析/生成加载向量 | 对话✅(`searchRagForChat`)、解析✅(`ragContextService`)、生成✅(后端`ragContextService`)、**生成页面前端缺KbMountBar** | ❌前端需补 |
| 10 | 入库→挂载→加载流程 | 后端完整；前端挂载页✅、解析页✅、**生成页缺挂载提示** | ❌前端需补 |

## 修改方案

### 一、后端修改

#### 1. MilvusClient默认host改为182.150.117.139

**文件**: `src/server/ruoyi-system/src/main/java/com/ruoyi/system/component/MilvusClient.java`

**修改**: 第32行 `milvusHost`默认值从`127.0.0.1`改为`182.150.117.139`

```java
// 前
@Value("${spring.ai.milvus.client.host:${rag.milvus.host:127.0.0.1}}")
// 后
@Value("${spring.ai.milvus.client.host:${rag.milvus.host:182.150.117.139}}")
```

#### 2. 确认DocumentParserService支持格式

**文件**: `src/server/ruoyi-system/src/main/java/com/ruoyi/system/component/DocumentParserService.java`

需确认`extractText`方法支持：excel、word、txt、pdf、md、docx、html、json。若缺少某种格式需补充解析逻辑。

### 二、前端修改

#### 3. 投标文件生成页面添加KbMountBar

**文件**: `src/front/src/views/ai-assistant/generate/index.vue`

**修改**: 在页面顶部添加`<kb-mount-bar>`组件，与解析页一致

```html
<kb-mount-bar :project-id="effectiveProjectId" @mounted-change="mountedKbCount = $event" />
```

需导入组件并添加`mountedKbCount`数据字段。

#### 4. 投标文件生成页面添加未挂载提示

**文件**: `src/front/src/views/ai-assistant/generate/index.vue`

**修改**: 当`mountedKbCount === 0`时显示提示"当前项目未挂载知识库，生成内容仅基于解析结果。建议前往项目知识挂载补充知识库。"

### 三、数据库修改

无需修改。`rag_knowledge_base`、`rag_knowledge_file`、`project_knowledge_base_mount`三表结构完整，已满足需求。

## 数据流说明

```
文档入库流程:
  用户上传文件 → RagKnowledgeFile(parseStatus=0, vectorStatus=0)
  → DocumentParserService.extractText() → 分块chunks
  → EmbeddingService.embed() → MilvusClient.addDocuments()
  → RagKnowledgeFile(vectorStatus=2, vectorCount=N)

项目挂载流程:
  用户选择知识库 → ProjectKnowledgeBaseMount(projectId, kbId)
  → RagKnowledgeBase.mountCount++

AI加载流程:
  AI对话: searchRagForChat(projectId) → mountMapper.selectKbIdsByProjectId → milvusClient.searchDocuments
  招标解析: ragContextService.searchAndBuildContext(projectId, keywords) → 同上
  投标生成: ragContextService.searchAndBuildContext(projectId, keywords) → 同上
```

## 不修改项

- EmbeddingService配置：ollama地址/模型/维度已正确
- 向量化状态展示：前端FileStatusTag已完整
- 后端RAG检索逻辑：三个场景均已集成`searchByProjectMount`
- 数据库表结构：无需变更
