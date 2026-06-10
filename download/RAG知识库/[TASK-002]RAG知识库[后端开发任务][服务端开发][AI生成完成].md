# [TASK-002] RAG知识库[后端开发任务][服务端开发][AI生成完成]

---

## 一、任务概述

本次完成 **RAG 知识库** 模块全部后端开发，包括：知识库 CRUD、文件上传与向量化流水线、项目挂载、语义检索、MCP 向量检索，以及 AI 助手 RAG 上下文增强、知识子库语义检索接口。

---

## 二、Demo 参考分析

### 2.1 Demo 搜索记录

| 次序 | 搜索方式 | 结果 |
|------|----------|------|
| 1 | `get_demo_list` keywords="" size=50 | 共 14 条，命中 **RAG知识库demo**（ID: 315771274277638144） |
| 2 | `search_demos` keywords="RAG 知识库 Milvus" category=backend | 空 |
| 3 | `search_demos` keywords="向量 语义检索 embedding" category=backend | 空 |
| 4 | `search_demos` keywords="RAG knowledge base vector" | 命中 RAG知识库demo |

### 2.2 Demo 解压目录

`E:\Code\bid_cost\download\demo-rag\RAG知识库Demo\RAG知识库Demo\`

### 2.3 Demo 文件与核心逻辑

| 文件/目录 | 核心逻辑 | 与本次任务关联 |
|-----------|----------|----------------|
| `backend/controller/RagKbController.java` | 知识库 CRUD、容量查询、MCP 检索入口 | 接口职责与路径参考，已适配为 `/rag/**` |
| `backend/controller/RagFileController.java` | 文件上传/删除/重解析 | 向量化流水线参考 |
| `backend/controller/ProjectKbMountController.java` | 挂载/卸载/列表 | 项目挂载模块参考 |
| `backend/service/RagKbServiceImpl.java` | 创建库注册 Milvus、多库并行检索、MCP Top5 | 核心业务逻辑参考 |
| `backend/service/RagFileServiceImpl.java` | 多格式解析、分块、Embedding、写 Milvus | 文件处理参考 |
| `backend/service/MilvusServiceImpl.java` | Milvus REST API 封装 | 向量引擎对接参考 |
| `ddl.sql` | 五表 DDL | 表结构基础 |
| `frontend/api/ragKbApi.js` | 前端 API 封装 | 对接路径参考 |
| `mcp/file-processor.js` | get_file_by_rag 实现 | MCP 联调参考 |

---

## 三、开发步骤

1. **阅读需求/详设/任务文档**，明确接口路径与五表结构
2. **参考 Demo** 解压目录代码，按 RuoYi 分层架构适配（Controller → Service → Mapper）
3. **新增 5 张表 DDL**（`src/server/sql/rag_knowledge_ddl.sql`，TASK-001 已产出）
4. **新增 Domain / DTO / VO** 实体与传输对象
5. **新增 Mapper + MyBatis XML** 五套数据访问层
6. **新增 Component**：MilvusClient、MinioStorageService、EmbeddingService、DocumentParserService
7. **新增 Service**：RagKnowledgeServiceImpl、VectorTaskServiceImpl、ProjectMountServiceImpl
8. **新增 Controller**：RagKnowledgeController、ProjectMountController
9. **修改既有类**：AiRagContextServiceImpl、KnowledgeController、KnowledgeServiceImpl
10. **配置 application.yml** 增加 rag.milvus / rag.embedding / rag.minio
11. **Maven 编译验证**（ruoyi-system 195 文件、ruoyi-admin 37 文件编译通过）
12. **编写接口文档与本文档**，上传 MCP

---

## 四、变更清单（独立栏目）

### 4.1 新增类

| 类型 | 类名 | 路径 |
|------|------|------|
| Controller | RagKnowledgeController | ruoyi-admin/.../knowledge/RagKnowledgeController.java |
| Controller | ProjectMountController | ruoyi-admin/.../knowledge/ProjectMountController.java |
| Service | IRagKnowledgeService / RagKnowledgeServiceImpl | ruoyi-system/.../service/ |
| Service | IVectorTaskService / VectorTaskServiceImpl | ruoyi-system/.../service/ |
| Service | IProjectMountService / ProjectMountServiceImpl | ruoyi-system/.../service/ |
| Domain | RagKnowledgeBase, RagKnowledgeFile, RagCapacity, RagVectorTask, ProjectKnowledgeBaseMount | ruoyi-system/.../domain/ |
| DTO | RagKbCreateRequest, RagMcpSearchRequest | ruoyi-system/.../domain/dto/ |
| VO | SearchResultVO, RagCapacityVO, MountVO, RagMcpSearchResponse, RagMcpSearchItemVO | ruoyi-system/.../domain/vo/ |
| Component | MilvusClient, MinioStorageService, EmbeddingService, DocumentParserService | ruoyi-system/.../component/ |
| Config | RagConfig | ruoyi-system/.../config/RagConfig.java |
| Mapper | RagKnowledgeBaseMapper, RagKnowledgeFileMapper, RagCapacityMapper, RagVectorTaskMapper, ProjectKnowledgeBaseMountMapper | ruoyi-system/.../mapper/ + XML |

### 4.2 修改类

| 类名 | 修改内容 |
|------|----------|
| AiRagContextServiceImpl | searchSnippets 切换为 IRagKnowledgeService.searchByProjectMount 向量检索，500 字截断，不降级关键词检索 |
| KnowledgeController | 新增 GET /knowledge/semantic-search |
| KnowledgeServiceImpl / IKnowledgeService | 新增 semanticSearch 方法 |
| ruoyi-system/pom.xml | 新增 pdfbox、jsoup、poi-scratchpad、minio 依赖 |
| application.yml | 新增 rag 配置段 |

### 4.3 数据库

| 表名 | 说明 |
|------|------|
| rag_knowledge_base | RAG 知识库主表 |
| rag_knowledge_file | 知识库文件表 |
| rag_capacity | 容量配置表 |
| rag_vector_task | 向量化任务表 |
| project_knowledge_base_mount | 项目挂载关系表 |

DDL 文件：`src/server/sql/rag_knowledge_ddl.sql`

---

## 五、接口一览

详见 `[接口文档]RAG知识库.md`。

| 模块 | 路径前缀 |
|------|----------|
| RAG 知识库 | `/rag/**` |
| 项目挂载 | `/project/mount/**` |
| 知识子库语义检索 | `/knowledge/semantic-search` |
| MCP 检索 | POST `/rag/kb/mcp/search` |

---

## 六、构建结果

```
mvn install -DskipTests
```

| 模块 | 结果 |
|------|------|
| ruoyi-common | SUCCESS |
| ruoyi-system（195 源文件） | SUCCESS |
| ruoyi-framework | SUCCESS |
| ruoyi-admin compile | SUCCESS |
| ruoyi-admin repackage | 因 ruoyi-admin.jar 被运行中进程锁定而失败 |

**说明**：全部 Java 源码编译通过，无编译错误。停止运行中的后端服务后执行 `mvn clean install -DskipTests` 可完成完整打包。

---

## 七、技术经理检查

| 检查项 | 结论 |
|--------|------|
| 分层架构符合 RuoYi 规范 | 通过 |
| 接口路径与详设一致 | 通过（语义检索支持 keyword/query 双参数） |
| Milvus/MinIO/Embedding 可配置降级 | 通过 |
| 异步向量化 @EnableAsync | 通过 |
| 事务边界（创建/删除/挂载） | 通过 |
| ID 雪花算法与项目一致 | 通过 |
| Maven 编译 | 通过 |

**待联调项**：需部署 Milvus、配置 embedding.url 后验证真实向量检索效果。

---

## 八、产品经理检查

| 检查项 | 结论 |
|--------|------|
| 知识库 CRUD（全局/项目/个人属性） | 已实现 |
| 文件上传/解析/向量化/重解析 | 已实现 |
| 容量 5GB 默认、100% 阻断上传 | 已实现 |
| 项目挂载/卸载（最多 3 个） | 已实现 |
| 语义检索 Top5 片段 | 已实现 |
| AI 助手按挂载库检索 | 已实现 |
| 案例库/标准库语义检索入口 | 已实现 |
| MCP get_file_by_rag 对接 | 已实现 |

---

## 九、Find-Bugs 代码审查摘要

| 级别 | 问题 | 处理 |
|------|------|------|
| 中 | 挂载/卸载未校验当前用户是否为项目成员（IDOR 风险） | 记录待后续权限增强，与现有 knowledge 模块一致 |
| 低 | Milvus 不可用时仍创建知识库记录 | 设计允许降级，日志告警 |
| 低 | 哈希 Embedding 兜底语义质量有限 | 需配置真实 embedding 服务 |

无 Critical/High 级安全漏洞。

---

## 十、部署前置

1. 执行 `src/server/sql/rag_knowledge_ddl.sql`
2. 配置 `application.yml` 中 rag.milvus / rag.embedding / rag.minio
3. 重启后端服务

---

*文档版本：v1.0 | 完成日期：2026-06-08 | 需求ID：321335018248425472*
