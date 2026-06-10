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
| 9 | AI对话/解析/生成加载向量 | 对话✅、解析✅、生成后端✅、**生成页面前端缺KbMountBar** | ❌前端需补 |
| 10 | 入库→挂载→加载流程 | 后端完整；前端挂载页✅、解析页✅、**生成页缺挂载提示** | ❌前端需补 |

## 修改方案

### 一、后端修改

#### 1. MilvusClient默认host改为182.150.117.139

**文件**: `MilvusClient.java`  
**修改**: `milvusHost`默认值从`127.0.0.1`改为`182.150.117.139`

#### 2. 确认DocumentParserService支持格式

**文件**: `DocumentParserService.java`  
需确认支持：excel、word、txt、pdf、md、docx、html、json

### 二、前端修改

#### 3. 投标文件生成页面添加KbMountBar

**文件**: `ai-assistant/generate/index.vue`  
添加`<kb-mount-bar>`组件，与解析页一致

#### 4. 投标文件生成页面添加未挂载提示

**文件**: `ai-assistant/generate/index.vue`  
当`mountedKbCount === 0`时显示提示

### 三、数据库修改

无需修改。三表结构完整。

## 数据流

```
入库: 上传→解析→分块→embedding→Milvus写入
挂载: 选知识库→ProjectKnowledgeBaseMount→mountCount++
加载: mountMapper查kbIds→milvusClient.searchDocuments→RAG上下文
```
