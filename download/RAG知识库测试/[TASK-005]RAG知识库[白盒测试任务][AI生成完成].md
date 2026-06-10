# [TASK-005] RAG知识库[白盒测试任务][AI生成完成]

---

## 一、审查概述

| 项目 | 内容 |
|------|------|
| 需求 ID | 321335018248425472 |
| 审查范围 | RAG 后端 Service/Controller/Component + 前端 rag 模块（第二轮复测） |
| 审查方法 | find-bugs 五阶段 + 配置变更专项审查 |
| 执行日期 | 2026-06-08（第二轮） |

---

## 二、审查文件清单（含本轮新增/变更）

| 模块 | 文件 | 状态 |
|------|------|------|
| Controller | RagKnowledgeController.java、ProjectMountController.java | ✓ |
| Service | RagKnowledgeServiceImpl、VectorTaskServiceImpl、ProjectMountServiceImpl、AiRagContextServiceImpl | ✓ |
| Component | **EmbeddingService.java**、**MilvusClient.java** | ✓ 本轮重点 |
| 配置 | **application.yml**、**start-backend.bat** | ✓ 本轮重点 |
| 前端 API | ragApi.js、constants/rag.js | ✓ |
| 前端页面 | KbManageTab.vue、KbFileTab.vue、mount/index.vue、CaseTab.vue、StandardTab.vue | ✓ |

---

## 三、第一轮已修复问题（第二轮复测确认）

| 文件 | 问题 | 修复 | 复测 |
|------|------|------|------|
| mount/index.vue | `p.id` 未定义 → projectId=undefined | 改用 `p.projectId`，`res.rows` 优先 | ✅ UI 挂载页正常 |
| CaseTab.vue / StandardTab.vue | 项目 ID 映射错误 | 同步修复 | ✅ 项目选择器加载正常 |
| constants/rag.js | mountedCount 与 mountCount 不一致 | mapKnowledgeBase 统一 | ✅ 列表挂载次数=3 |
| VectorTaskServiceImpl | 上传/删除/重解析 IDOR | assertCanEditKb | ✅ 代码仍在位 |
| IRagKnowledgeService | 权限入口 | assertCanEditKb 公开方法 | ✅ |

---

## 四、第二轮配置变更审查

### 4.1 MilvusClient.java

```java
@Value("${spring.ai.milvus.client.host:${rag.milvus.host:127.0.0.1}}")
@Value("${spring.ai.milvus.client.port:${rag.milvus.port:19530}}")
```

| 维度 | 结论 |
|------|------|
| 配置优先级 | ✅ spring.ai.milvus.client.* → rag.milvus.* → 默认 127.0.0.1 |
| 降级策略 | ✅ isAvailable() 失败时不抛致命异常，search 返回 error 字段 |
| 风险 | ⚠️ 默认回退 127.0.0.1：未设环境变量时仍连本机；start-backend.bat 已补环境变量 |
| 运行时验证 | ⚠️ 远程 182.150.117.139:19530 Connection refused，与 UI 向量化阻塞一致 |

### 4.2 EmbeddingService.java

| 维度 | 结论 |
|------|------|
| Provider 路由 | ✅ `rag.embedding.provider=ollama` 时走 Ollama |
| API 兼容 | ✅ 先 `/api/embed`，失败回退 `/api/embeddings` |
| 默认地址 | ✅ 默认 `http://182.150.117.139:11434`（非本机） |
| 模型配置 | ⚠️ 默认 `bge-m3:latest`，远程 Ollama 无此模型 → embed 可能失败或走哈希降级 |
| 维度 | dimension=1024 与 bge-m3 一致；若改 nomic 需同步 Milvus collection schema |
| 哈希降级 | ⚠️ HTTP/Ollama 均失败时用确定性哈希向量，语义检索质量无保障但系统不崩溃 |

### 4.3 application.yml / start-backend.bat

| 项 | 评估 |
|----|------|
| 环境变量占位 | ✅ `${MILVUS_HOST:182.150.117.139}` 等，便于部署切换 |
| 启动脚本传参 | ✅ `-DMILVUS_HOST=...` 注入 Spring |
| 秘密信息 | ✅ 无硬编码密钥；仅服务地址 |

---

## 五、待处理问题（按优先级，第二轮更新）

### P0 — 授权/IDOR（仍未修复）

| 严重度 | 位置 | 问题 | 建议 |
|--------|------|------|------|
| Critical | RagKnowledgeServiceImpl.resolveMcpKbIds | 传入任意 kb_ids 即可跨库检索 | 校验 kb 归属或限服务 Token |
| High | RagKnowledgeController | GET 单库详情/检索无读权限 | assertCanReadKb |
| High | VectorTaskServiceImpl.listFiles | 任意 kbId 可查文件列表（无 assertCanEditKb/Read） | 增加读权限 |
| High | ProjectMountServiceImpl | 挂载/卸载未校验项目成员 | checkProjectPermission |
| High | searchByProjectMount | 任意 projectId 语义检索 | 校验项目成员 |

### P1 — 安全与稳定性

| 严重度 | 位置 | 问题 | 建议 |
|--------|------|------|------|
| Medium | MinioStorageService | 文件名路径穿越 | getFileName() + normalize |
| Medium | VectorTaskServiceImpl | @Async 与事务竞态 | afterCommit 调度 |
| Medium | RagKnowledgeServiceImpl | Milvus 失败文件卡 parse_status=1 | 超时置 failed + 可重试 |
| Medium | search topK | 无硬上限 | min(topK, 20) |
| **New** | EmbeddingService | Ollama 模型缺失静默降级哈希 | 启动时校验模型存在，失败告警 |
| **New** | MilvusClient | 连接失败任务长期 status=1 | 增加失败状态与 parse_error 写入 |

### P2 — 代码质量

| 严重度 | 位置 | 问题 |
|--------|------|------|
| Low | 多处 Service | generateId 重复 |
| Low | CaseTab/StandardTab | 语义检索逻辑重复 |
| Low | KbFileTab.vue | 上传前无前端校验 |
| Low | mount 可挂载列表 | 已挂载项未过滤（UI/后端） |

---

## 六、安全清单（第二轮抽检）

| 检查项 | RagKnowledgeController | VectorTaskServiceImpl | mcpSearch |
|--------|------------------------|----------------------|-----------|
| SQL 注入 | ✅ 参数化 | ✅ | N/A |
| IDOR 写操作 | ✅ assertCanEditKb | ✅ 上传/删/重解析 | N/A |
| IDOR 读操作 | ❌ 无 | ❌ listFiles | ❌ kb_ids 任意 |
| 注入（关键词） | N/A | N/A | ✅ 仅传 Milvus，无 SQL |
| DoS | ⚠️ topK 未限 | ⚠️ 大文件解析 | ⚠️ 多 kb × 多 keyword |
| 信息泄露 | ⚠️ parse_error 含内网地址 | — | warning 字段含 Milvus 错误 |

---

## 七、架构评估（维持 + 补充）

| 维度 | 结论 |
|------|------|
| 分层架构 | ✅ Controller → Service → Mapper/Component |
| 配置外置 | ✅ 第二轮 Milvus/Ollama 已外置，符合部署实践 |
| 组件职责 | ✅ EmbeddingService / MilvusClient 解耦合理 |
| 授权分散 | ⚠️ 仍建议 RagAccessControl 统一 canRead/canWrite |
| MCP 隔离 | ⚠️ `/rag/kb/mcp/search` 应对普通用户 JWT 关闭或限流 |

---

## 八、通过审查项

- MyBatis 参数化查询
- KB 写操作 assertCanEditKb（增删改、文件写）
- 挂载业务规则（个人库不可挂、最多 3 个）
- 文件 20MB 与类型白名单
- Milvus/Embedding 降级不导致进程崩溃
- MCP 检索 MCP_RAG_MAX_FILE_IDS 上限
- 前端删除确认、文件状态轮询
- **第二轮**：远程地址配置链正确，无本机硬编码（除 Milvus 默认回退）

---

## 九、审查结论（第二轮）

| 维度 | 结论 |
|------|------|
| 安全性 | ⚠️ P0 IDOR 仍未闭合；配置变更未引入新漏洞 |
| 功能正确性 | ✅ 前端 projectId/mountCount 修复经 UI 验证；向量化链路受基础设施阻塞 |
| 可运维性 | ✅ start-backend.bat + application.yml 支持远程 Milvus/Ollama |
| 代码质量 | ✅ EmbeddingService Ollama 双 API 回退设计合理 |

**白盒测试结论（第二轮）**：代码层面可继续联调；**必须先解决 Milvus 连通与 Ollama 模型** 才能完成向量化端到端验收；**P0 授权问题建议在下一迭代集中修复**后再做安全复测。

---

*文档版本：v2.0（第二轮复测）| 步骤 ID：321585508425093135 | 完成日期：2026-06-08*
