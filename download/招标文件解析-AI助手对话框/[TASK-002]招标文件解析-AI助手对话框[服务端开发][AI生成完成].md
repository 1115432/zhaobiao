# [TASK-002]招标文件解析-AI助手对话框[服务端开发][AI生成完成]

## 一、任务概述

本次完成后端 **AI 助手对话模块** 全链路：会话/消息 CRUD、SSE 流式问答、解析上下文组装、RAG 知识增强、三模型路由及中止生成。数据库 DDL 已由 TASK-001 完成（`bid_ai_chat_session` / `bid_ai_chat_message`）。

**需求ID**：321585411045937152  
**编译验证**：`mvn compile -pl ruoyi-system,ruoyi-admin -am` 通过（若后端进程占用 jar，`mvn clean install` 需先停服）

---

## 二、Demo 参考分析

### 2.1 解压目录

| Demo | 解压路径 |
|------|----------|
| RAG知识库demo (315771274277638144) | `E:\Code\bid_cost\download\ai-chat-dialog-demo\rag-demo-extracted\RAG知识库Demo\` |
| AI-dialog-demo (308570763120037888) | `E:\Code\bid_cost\download\ai-chat-dialog-demo\ai-dialog-extracted\ai-demo\` |

### 2.2 Demo 文件与核心逻辑

**RAG Demo**

| 文件 | 核心逻辑 |
|------|----------|
| `backend/service/RagKbServiceImpl.java` | 多库并行检索、Top-K 合并排序 |
| `backend/service/ProjectKbMountServiceImpl.java` | 项目挂载列表查询 |
| `backend/controller/RagKbController.java` | 语义检索 HTTP 入口 |
| `mcp/file-processor.js` | MCP get_file_by_rag 对接模式 |

**AI-dialog Demo**

| 文件 | 核心逻辑 |
|------|----------|
| `app.py` | `/api/chat` 接收消息、调用 DeepSeek、返回 JSON |
| `chat.html` | 前端消息气泡与发送交互 |

### 2.3 与本次任务关联性

- **RAG Demo**：直接复用现有 `IRagKnowledgeService.searchByProjectMount`、`IProjectMountService.listMounted`，编排层 `searchRagForChat` 对齐 Demo 的挂载限定检索。
- **AI-dialog Demo**：参考 OpenAI 兼容 `/chat/completions` 调用模式；**未引入** MCP 进程管理。

---

## 三、开发步骤

| 步骤 | 内容 |
|------|------|
| 1 | 新增 Entity/DTO/VO：`BidAiChatSession`、`BidAiChatMessage`、请求/响应对象 |
| 2 | 新增 Mapper + XML：会话/消息 CRUD、逻辑删除、序号递增 |
| 3 | 新增 Service：会话管理、消息管理、问答编排 `AiChatOrchestratorServiceImpl` |
| 4 | 新增 Component：三模型客户端、`AiChatModelRouter`、流式任务注册表 |
| 5 | 扩展 `IAiExternalClient.chatStream`，由 `AiExternalClientImpl` 经路由器分发 |
| 6 | 新增 `AiChatController`，暴露 7 个 REST/SSE 接口 |
| 7 | `application.yml` 增加 `ai.chat.*` 三模型配置（无 api-key 时 Mock 流式） |
| 8 | `mvn compile` 验证编译 |

---

## 四、修改文件清单

### 4.1 新增类

| 类型 | 类名 | 路径 |
|------|------|------|
| Entity | BidAiChatSession | ruoyi-system/.../domain/ |
| Entity | BidAiChatMessage | 同上 |
| DTO | AiChatSendRequest, AiChatSessionDTO, AiChatStopRequest | .../domain/dto/ |
| VO | AiChatSessionVO, AiChatMessageVO, AiChatRagRefVO | .../domain/vo/ |
| Mapper | BidAiChatSessionMapper, BidAiChatMessageMapper | .../mapper/ + xml |
| Service | IBidAiChatSessionService, IBidAiChatMessageService, IAiChatOrchestratorService | .../service/ |
| ServiceImpl | BidAiChatSessionServiceImpl, BidAiChatMessageServiceImpl, AiChatOrchestratorServiceImpl | .../service/impl/ |
| Component | IAiChatModelClient, AbstractAiChatModelClient | .../component/ |
| Component | DeepSeekChatClient, GlmChatClient, KimiChatClient | 同上 |
| Component | AiChatModelRouter, AiChatStreamTaskRegistry, AiChatStreamTask | 同上 |
| Component | AiChatEventWriter, AiChatStreamCallback | 同上 |
| Controller | AiChatController | ruoyi-admin/.../project/ |

### 4.2 修改类

| 类名 | 修改内容 |
|------|----------|
| IAiExternalClient | 新增 `chatStream` 方法 |
| AiExternalClientImpl | 实现 chatStream，委托 AiChatModelRouter |
| application.yml | 新增 ai.chat.deepseek/glm/kimi 配置块 |

### 4.3 数据库

| 表 | 状态 |
|----|------|
| bid_ai_chat_session | 引用 TASK-001 DDL（`sql/ai_chat_ddl.sql`） |
| bid_ai_chat_message | 同上 |

---

## 五、HTTP 接口

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | /ai-assistant/chat/sessions | 历史会话列表 |
| POST | /ai-assistant/chat/sessions | 新建会话 |
| PUT | /ai-assistant/chat/sessions/{id} | 重命名 |
| DELETE | /ai-assistant/chat/sessions/{id} | 逻辑删除 |
| GET | /ai-assistant/chat/sessions/{id}/messages | 消息列表 |
| POST | /ai-assistant/chat/send | SSE 流式发送 |
| POST | /ai-assistant/chat/stop | 中止生成 |

详见 `[接口文档]AI助手对话接口.md`。

---

## 六、业务规则落点

| 规则 | 实现位置 |
|------|----------|
| BR-002 | `validateParseContext` 校验 parse_status=parsed |
| BR-003 | `searchRagForChat` → `searchByProjectMount` |
| BR-005 | 会话查询/操作均带 user_id 校验 |
| BR-006/BR-007 | `buildSystemPrompt` 免责声明与冲突处理指令 |

---

## 七、技术经理审查

| 项 | 结论 |
|----|------|
| 分层 | Controller → Orchestrator → Session/Message Service → Mapper，符合 RuoYi 惯例 |
| 模块依赖 | system 层用 `AiChatEventWriter` 解耦 SseEmitter，避免 webmvc 污染 |
| 流式 | 异步 CompletableFuture + 内存任务表，支持 stop |
| 模型 | 三客户端 + Router，配置化 API Key，默认 Mock 可联调 |
| 复用 | 未重复实现 RAG/解析，直接引用现有 Service |

---

## 八、产品经理审查

| 需求点 | 覆盖 |
|--------|------|
| 多模型 DeepSeek/GLM/Kimi | ✓ model_code 路由 |
| 解析上下文 file/global | ✓ contextMode + buildParseContext |
| RAG 挂载感知与降级 | ✓ searchRagForChat + System Prompt 提示 |
| 历史会话 CRUD | ✓ sessions 全套接口 |
| 停止生成 | ✓ /stop + taskId |
| 知识引用存储 | ✓ rag_refs JSON |

---

## 九、Find-Bugs 自检摘要

| 检查项 | 结论 |
|--------|------|
| IDOR | 会话/消息/中止均校验 userId，通过 |
| 注入 | MyBatis 参数绑定，无拼接 SQL |
| DoS | SSE 120s 超时；Mock 流式有 sleep 间隔 |
| 信息泄露 | 模型 API 错误做通用提示 |
| 竞态 | stop 使用 AtomicBoolean，可接受 |

未发现需阻断上线的 Critical/High 问题。

---

*文档版本：v1.0 | 2026-06-08*
