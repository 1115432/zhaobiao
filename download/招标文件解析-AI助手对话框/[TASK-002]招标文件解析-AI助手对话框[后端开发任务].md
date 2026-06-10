# [TASK-002] 招标文件解析-AI助手对话框 — 后端开发任务

## 要做什么？

新增 AI 助手对话模块（会话 CRUD、消息查询、SSE 流式发送、停止生成），实现问答编排（解析上下文 + RAG 检索 + 多模型流式生成），扩展模型路由与 IAiExternalClient 流式能力。

---

## 类清单与职责

### Controller

| 类名 | 路径 | 作用 |
|------|------|------|
| AiChatController | ruoyi-admin/.../project/AiChatController.java | 会话 CRUD、消息查询、流式发送、停止生成 |

### Service 接口与实现

| 类名 | 路径 | 作用 |
|------|------|------|
| IAiChatOrchestratorService | ruoyi-system/.../service/ | 问答编排：上下文组装→RAG→模型调用→持久化 |
| AiChatOrchestratorServiceImpl | ruoyi-system/.../service/impl/ | 编排实现 |
| IBidAiChatSessionService | 同上 | 会话 CRUD、标题摘要、逻辑删除 |
| BidAiChatSessionServiceImpl | .../impl/ | 会话业务 |
| IBidAiChatMessageService | 同上 | 消息写入与按会话查询 |
| BidAiChatMessageServiceImpl | .../impl/ | 消息业务 |

### Mapper

| 类名 | 路径 | 作用 |
|------|------|------|
| BidAiChatSessionMapper | ruoyi-system/.../mapper/ | 会话数据访问 |
| BidAiChatMessageMapper | 同上 | 消息数据访问 |

### Entity

| 类名 | 路径 | 作用 |
|------|------|------|
| BidAiChatSession | ruoyi-system/.../domain/ | 会话实体 |
| BidAiChatMessage | 同上 | 消息实体 |

### DTO / VO

| 类名 | 路径 | 作用 |
|------|------|------|
| AiChatSendRequest | .../domain/dto/ | 发送消息请求 |
| AiChatSessionDTO | 同上 | 创建/重命名会话 |
| AiChatSessionVO | .../domain/vo/ | 历史列表展示 |

### Component（模型路由）

| 类名 | 路径 | 作用 |
|------|------|------|
| AiChatModelRouter | .../component/ | 按 model_code 路由至对应模型客户端 |
| IAiChatModelClient | 同上 | 统一流式对话接口 |
| DeepSeekChatClient | 同上 | 调用 DeepSeek OpenAI 兼容流式 API |
| GlmChatClient | 同上 | 调用智谱 GLM 流式 API |
| KimiChatClient | 同上 | 调用月之暗面 Kimi 流式 API |

### 现有类（引用 / 修改）

| 类名 | 状态 | 作用 |
|------|------|------|
| AiAssistantController | 引用 | 解析 CRUD 不变；对话接口独立 AiChatController |
| IBidParseResultService | 引用 | 加载解析上下文 |
| IProjectMountService | 引用 | 挂载列表 |
| IAiRagContextService | 引用 | RAG 片段检索 |
| IAiExternalClient | 修改 | 新增 chatStream 方法 |
| AiExternalClientImpl | 修改 | 实现三模型流式调用 |

---

## HTTP 接口

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | /ai-assistant/chat/sessions | 当前用户+项目的历史会话列表 |
| POST | /ai-assistant/chat/sessions | 新建会话 |
| PUT | /ai-assistant/chat/sessions/{id} | 重命名会话 |
| DELETE | /ai-assistant/chat/sessions/{id} | 逻辑删除会话及消息 |
| GET | /ai-assistant/chat/sessions/{id}/messages | 查询会话全部消息 |
| POST | /ai-assistant/chat/send | 发送消息（SSE 流式响应） |
| POST | /ai-assistant/chat/stop | 中止当前生成任务 |

---

## 核心方法及作用

### sendMessage（问答主流程）

**输入**：sessionId（可空自动建会话）、projectId、parseResultId、contextMode、modelCode、content  
**输出**：SSE 流式 AI 回复，完成后持久化

| 步骤 | 作用 |
|------|------|
| 第1步 | 校验用户登录与项目访问权限 |
| 第2步 | 校验 contextMode=file 时 parseResultId 必填且 parse_status=parsed，否则返回业务提示 |
| 第3步 | 获取或创建 bid_ai_chat_session，写入 model_code |
| 第4步 | 持久化用户消息（role=user，seq_no 递增） |
| 第5步 | 加载会话历史消息（最近 N 条）作为多轮上下文 |
| 第6步 | 若 contextMode=file，读取 bid_parse_result 结构化摘要组装解析上下文 |
| 第7步 | 查询项目已挂载知识库；有挂载则调用 RAG 检索 Top-5 片段，无挂载记录降级标记 |
| 第8步 | 组装业务 System Prompt（角色定义+解析摘要+RAG片段+冲突处理规则+免责声明） |
| 第9步 | 经 AiChatModelRouter 调用所选模型流式生成 |
| 第10步 | 流式推送至前端；用户中止则保留已生成部分 |
| 第11步 | 持久化 assistant 消息（含 model_code、rag_refs） |
| 第12步 | 更新 session.message_count、title（首条用户问题截取）、update_time |

**异常场景：**

- 关联文件未解析 → 阻断发送，提示先完成解析或切换全局模式（BR-002）
- 项目未挂载知识库 → 跳过 RAG，回复中提示可前往挂载（BR-003 降级）
- 解析结果与知识库冲突 → System Prompt 要求以解析结果为准并说明差异（BR-007）
- 模型 API 失败 → SSE 推送错误事件，不写入 assistant 消息

### buildParseContext（解析上下文加载）

**职责**：将 bid_parse_result 关键字段压缩为问答可用的文本摘要。

| 步骤 | 作用 |
|------|------|
| 第1步 | 按 parseResultId 查询解析记录 |
| 第2步 | 提取 project_summary、qualification_req、scoring_criteria、raw_ai_response 中的 riskItems |
| 第3步 | 拼接为结构化摘要文本（控制总长度避免 Token 溢出） |
| 第4步 | 返回摘要字符串 |

**复用**：IBidParseResultService.selectBidParseResultById

### searchRagForChat（RAG 知识增强）

| 步骤 | 作用 |
|------|------|
| 第1步 | 调用 IAiRagContextService.searchSnippets(projectId, userQuestion) |
| 第2步 | 内部经 IRagKnowledgeService.searchByProjectMount 限定挂载范围 |
| 第3步 | 将 SearchResultVO 转为 rag_refs 结构供消息存储与前端展示 |
| 第4步 | 无挂载或无命中时返回空列表 |

**复用**：AiRagContextServiceImpl、IRagKnowledgeService

### stopGeneration（中止生成）

| 步骤 | 作用 |
|------|------|
| 第1步 | 根据 taskId 查找内存中的 SSE 任务句柄 |
| 第2步 | 中断模型流式连接 |
| 第3步 | 将已生成部分内容作为 assistant 消息持久化 |
| 第4步 | 清理任务注册 |

---

## 业务规则映射

| 规则 | 设计落点 |
|------|----------|
| BR-001 | 权限与解析模块一致，AiChatController 复用登录态 |
| BR-002 | sendMessage 第2步校验 parse_status |
| BR-003 | searchRagForChat 限定 project 挂载库 |
| BR-004 | 消息表 model_code 按条记录；切换不影响历史 |
| BR-005 | 会话查询带 user_id 条件 |
| BR-006 | System Prompt 附加免责声明 |
| BR-007 | Prompt 冲突处理指令 |

---

## 枚举与状态

| 域 | 取值 | 说明 |
|----|------|------|
| context_mode | file / global | 当前文件 / 全局对话 |
| model_code | deepseek / glm / kimi | 三模型 |
| parse_status（阻断） | parsed 才可 file 模式 | BR-002 |
| role | user / assistant | 消息角色 |
