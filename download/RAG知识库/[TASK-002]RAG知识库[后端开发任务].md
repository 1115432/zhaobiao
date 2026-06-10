# [TASK-002] RAG知识库 - 后端开发任务

## 一、要做什么？

新增 RAG 知识库 CRUD、文件上传与向量化流水线、项目挂载、MCP 语义检索；修改 AI 助手 RAG 上下文检索与知识子库语义检索；对接 MinIO 与 Milvus。

## 二、有哪些类？

### 2.1 RAG 知识库模块（新增）

| 类名 | 路径 | 作用 |
|------|------|------|
| RagKnowledgeController | ruoyi-admin/.../knowledge/RagKnowledgeController.java | 知识库 CRUD、容量、语义检索 HTTP 入口 |
| IRagKnowledgeService | ruoyi-system/.../service/IRagKnowledgeService.java | 知识库业务接口 |
| RagKnowledgeServiceImpl | ruoyi-system/.../service/impl/RagKnowledgeServiceImpl.java | 知识库 CRUD、Milvus 集合、检索编排 |
| RagKnowledgeBaseMapper | ruoyi-system/.../mapper/RagKnowledgeBaseMapper.java | 知识库主表数据访问 |
| RagKnowledgeFileMapper | ruoyi-system/.../mapper/RagKnowledgeFileMapper.java | 知识库文件表数据访问 |
| RagCapacityMapper | ruoyi-system/.../mapper/RagCapacityMapper.java | 容量表数据访问 |
| RagKnowledgeBase | ruoyi-system/.../domain/RagKnowledgeBase.java | 知识库实体 |
| RagKnowledgeFile | ruoyi-system/.../domain/RagKnowledgeFile.java | 知识库文件实体 |
| RagCapacity | ruoyi-system/.../domain/RagCapacity.java | 容量实体 |
| RagKbCreateRequest | ruoyi-system/.../domain/dto/ | 创建/编辑请求 DTO |
| SearchResultVO | ruoyi-system/.../domain/vo/SearchResultVO.java | 语义检索结果 VO |
| MilvusClient | ruoyi-system/.../component/MilvusClient.java | Milvus 向量引擎封装 |
| MinioStorageService | ruoyi-system/.../component/MinioStorageService.java | MinIO 文件存储封装 |

**RagKnowledgeController 接口清单**

| 方法 | 路径 | 作用 |
|------|------|------|
| GET | /rag/knowledge-base | 知识库列表（支持 attr 筛选） |
| POST | /rag/knowledge-base | 创建知识库 |
| PUT | /rag/knowledge-base/{id} | 编辑知识库 |
| DELETE | /rag/knowledge-base/{id} | 删除知识库（同步删文件、向量、Milvus 集合） |
| GET | /rag/capacity | 查询当前用户/租户容量 |
| POST | /rag/files/upload | 上传文件到指定知识库 |
| GET | /rag/files | 文件列表（kbId 必填） |
| DELETE | /rag/files/{fileId} | 删除文件 |
| POST | /rag/files/{fileId}/reparse | 重新解析 |
| GET | /rag/search | 单库语义检索 |
| POST | /rag/kb/mcp/search | MCP 向量检索（get_file_by_rag） |

**IRagKnowledgeService 核心方法**

| 方法 | 作用 |
|------|------|
| createKnowledgeBase | 校验名称/属性/权限/唯一性 → 写入 rag_knowledge_base → 注册 Milvus 集合 |
| deleteKnowledgeBase | 校验权限 → 删 MinIO/Milvus → 逻辑删文件与库 → 释放容量 → 清理挂载关系 |
| semanticSearch | 校验关键词与知识库 → 向量化关键词 → Milvus Top5 检索 → 组装 SearchResultVO |
| searchByProjectMount | 按 project_id 查挂载 kb_id → 多集合并行检索 → 合并排序 Top5 |

**复用组件**

| 组件 | 状态 | 用途 |
|------|------|------|
| BaseController / AjaxResult | 引用 | 统一响应 |
| SecurityUtils.getUserId() | 引用 | 当前用户 |
| KnowledgeServiceImpl.generateId 模式 | 引用 | 雪花 ID 生成策略 |

### 2.2 向量化任务模块（新增）

| 类名 | 作用 |
|------|------|
| IVectorTaskService | 向量化任务接口 |
| VectorTaskServiceImpl | 解析、分块、Embedding、写入 Milvus |
| RagVectorTaskMapper | 任务表 CRUD |
| RagVectorTask | 任务实体 |
| EmbeddingService | 文本向量化（调用 Embedding API） |
| DocumentParserService | 多格式文件解析（MD/PDF/DOCX 等） |

**IVectorTaskService 核心方法**

| 方法 | 作用 |
|------|------|
| uploadFile | 校验库/格式/容量 → 上传 MinIO → 写入 rag_knowledge_file → 投递异步任务 |
| executeParseTask | 读 MinIO → 解析分块 → Embedding → 写 Milvus → 更新文件/库/容量统计 |
| reparseFile | 校验失败状态 → 清理 Milvus 向量 → 重置状态 → 重新投递任务 |

**调用方**：RagKnowledgeController.uploadFile、RagKnowledgeController.reparseFile

### 2.3 项目挂载模块（新增）

| 类名 | 路径 | 作用 |
|------|------|------|
| ProjectMountController | ruoyi-admin/.../knowledge/ProjectMountController.java | 挂载 HTTP 入口 |
| IProjectMountService | ruoyi-system/.../service/IProjectMountService.java | 挂载业务接口 |
| ProjectMountServiceImpl | ruoyi-system/.../service/impl/ProjectMountServiceImpl.java | 挂载/卸载逻辑 |
| ProjectKnowledgeBaseMountMapper | ruoyi-system/.../mapper/ | 挂载关系 CRUD |
| ProjectKnowledgeBaseMount | ruoyi-system/.../domain/ | 挂载实体 |
| MountVO | ruoyi-system/.../domain/vo/ | 已挂载列表展示 |

**ProjectMountController 接口清单**

| 方法 | 路径 | 作用 |
|------|------|------|
| GET | /project/mount/list | 已挂载列表（projectId 必填） |
| GET | /project/mount/available | 可挂载列表（全局+个人+可用项目库） |
| POST | /project/mount | 挂载知识库 |
| DELETE | /project/mount | 解除挂载（projectId + kbId） |

**IProjectMountService 核心方法**

| 方法 | 作用 |
|------|------|
| mount | 校验项目/知识库/去重 → 写入 project_knowledge_base_mount → mount_count 加 1 |
| unmount | 校验挂载关系 → 逻辑删除 → mount_count 减 1 |

**引用**：BidProjectMapper 校验项目存在

### 2.4 AI 助手 RAG 增强（修改）

| 类名 | 状态 | 作用 |
|------|------|------|
| IAiRagContextService | 引用 | RAG 上下文检索接口，签名不变 |
| AiRagContextServiceImpl | 修改 | 实现切换为向量语义检索 |
| AiAssistantOrchestratorServiceImpl | 引用 | 对话编排，调用 ragContextService |

**AiRagContextServiceImpl.searchSnippets（修改）**

| 步骤 | 作用 |
|------|------|
| 接收 projectId、keywords | 输入参数 |
| 调用 IRagKnowledgeService.searchByProjectMount | 项目级向量检索 |
| 将 SearchResultVO 转为 snippet 文本列表 | 格式转换 |
| 每条 snippet 截断至 500 字符 | 避免上下文溢出 |
| 无挂载或无结果时返回空列表 | 不降级关键词检索 |

### 2.5 知识子库语义检索增强（修改）

| 类名 | 状态 | 说明 |
|------|------|------|
| KnowledgeController | 引用 | 新增语义检索端点 |
| KnowledgeServiceImpl | 引用 | 新增语义检索编排方法 |
| IRagKnowledgeService | 引用 | 底层检索能力 |

**KnowledgeController 新增接口**

| 方法 | 路径 | 作用 |
|------|------|------|
| GET | /knowledge/semantic-search | 案例库/行业标准库语义检索 |

**KnowledgeServiceImpl 语义检索流程**

| 步骤 | 作用 |
|------|------|
| 接收 keyword、itemType（CASE/STANDARD） | 输入参数 |
| 根据 itemType 确定检索范围 | 关联行业标准库向量或案例关联文件 |
| 调用 IRagKnowledgeService 执行语义检索 | 底层检索 |
| 返回 SearchResultVO 列表 | 供前端抽屉展示 |

## 三、Milvus 集合命名规则

格式：`rag_kb_{kbId}`，与 `rag_knowledge_base.collection_name` 一致，删除库时同步 drop collection。

## 四、支持文件格式

MD、TXT、DOC、DOCX、PDF、XLS、XLSX、CSV、PPT、PPTX、HTML、JSON、YAML、XML

## 五、容量规则

- 默认租户容量 5GB
- 使用率 ≥80% 页面警告
- 100% 阻断新上传
- 删除文件/库释放容量
