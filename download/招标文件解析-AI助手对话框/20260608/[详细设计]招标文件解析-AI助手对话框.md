# [详细设计]招标文件解析-AI助手对话框

## 文档信息

| 项目 | 内容 |
|------|------|
| 所属平台 | AI 智能招投标成本核控综合管理平台 |
| 所属模块 | AI 智能助手 → 招标文件解析 |
| 子需求 | AI智能助手-子 |
| 端类型 | PC 端 |
| 文档版本 | v1.0 |
| 创建日期 | 2026-06-08 |
| 关联需求 | 321585411045937152 |

---

## 1. 概述

### 1.1 文档目的

在需求文档、概要设计与原型约束下，明确「招标文件解析页右侧 AI 助手对话框」的实现方案，指导会话持久化、多模型问答、解析上下文关联、RAG 知识增强及历史会话管理的前后端开发。**不扩展**投标文件生成、文件智能检查模块的对话框改造。

### 1.2 系统范围

| 模块 | 状态 | 说明 |
|------|------|------|
| AI 助手对话面板 | <span style="color:yellow">（修改）</span> | AiChatPanel 由 Mock 升级为真实接口 |
| 解析页上下文联动 | <span style="color:yellow">（修改）</span> | parse/index.vue 向面板传递项目/文件/解析状态 |
| 会话与消息管理 | <span style="color:red">（新增）</span> | bid_ai_chat_session / bid_ai_chat_message |
| 问答编排服务 | <span style="color:red">（新增）</span> | 解析上下文 + RAG 检索 + 多模型流式生成 |
| 模型路由适配 | <span style="color:red">（新增）</span> | DeepSeek / GLM / Kimi 三模型切换 |
| 知识库挂载条 | **（引用）** | KbMountBar 已对接挂载 API，对话面板感知挂载状态 |
| 解析结果查询 | **（引用）** | IBidParseResultService |
| RAG 项目检索 | **（引用）** | IRagKnowledgeService.searchByProjectMount |
| RAG 上下文组装 | **（引用）** | IAiRagContextService |
| 解析编排服务 | **（引用）** | IAiAssistantOrchestratorService（仅解析链路，不复用其 executeParse 作问答） |

### 1.3 现状与差异（调研结论）

**已有能力：**

- 解析页三栏布局、AI 助手折叠开关、KbMountBar 挂载条、AiChatPanel UI 原型均已落地（**引用**）。
- `bid_parse_result`、`project_knowledge_base_mount`、`rag_knowledge_base` 等表已在 `ry-vue` 库存在（**引用**）。
- `AiRagContextServiceImpl` 已实现按项目挂载库向量检索（**引用**）。
- `ProjectMountController` 提供 `/project/mount/list`（**引用**）；前端 KbMountBar 仍调用旧路径 `/project/kb-mount/list`，需统一（**修改**）。

**缺失能力：**

- 无 `bid_ai_chat_*` 表；无 AiChatController / 问答编排 Service。
- AiChatPanel 全部 Mock（消息、历史、模型、回复）。
- 面板与左侧选中文件、中间解析详情无数据绑定；切换文件不更新上下文。
- 提问时不触发 RAG；无流式回复、停止生成、历史恢复。

**与父级详设关系**：`[详细设计]AI智能助手-子` 将 AiChatPanel 标注为「暂保留 Mock」；本文档覆盖该子范围，父文档其余闭环（解析/生成/检查编排）保持不变。

### 1.4 设计原则

- **严格对齐需求**：功能边界仅限需求文档 3.1~3.6 与概要设计 2.1 核心规则，不发散 MCP 工具调用、Skill/Rule 管理等通用 AI 对话平台能力。
- **复用优先**：RAG 检索、解析结果读取、项目挂载查询均调用现有 Service，不重复实现向量引擎。
- **独立会话域**：业务会话表 `bid_ai_chat_*` 独立于 `ry-ai-chat` 库的 `ai_session/ai_message`（通用 AI 对话平台），避免模型与权限混淆。
- **伪代码原则**：详设描述「做什么」，不写注解、具体方法调用、完整 SQL（DDL 章节除外）。

### 1.5 Demo 参考说明

已下载并解压以下 Demo 至 `E:\Code\bid_cost\download\ai-chat-dialog-demo\`：

| Demo | ID | 解压目录 | 核心逻辑 | 与本次任务关联 |
|------|-----|----------|----------|----------------|
| RAG知识库demo | 315771274277638144 | `rag-demo-extracted/RAG知识库Demo/` | 知识库 CRUD、项目挂载、Milvus 检索、MCP search | **直接复用** IRagKnowledgeService / IProjectMountService 能力，参考 searchByProjectMount 编排 |
| AI-dialog-demo链路验证 | 308570763120037888 | `ai-dialog-extracted/ai-demo/` | FastAPI + DeepSeek 调用 + MCP 进程管理 | 参考流式 HTTP 对话模式；**不引入** MCP 进程管理到本模块 |

**RAG Demo 关键文件：**

| 文件 | 核心逻辑 |
|------|----------|
| `backend/service/RagKbServiceImpl.java` | 多库并行检索、Top-K 合并排序 |
| `backend/service/ProjectKbMountServiceImpl.java` | 项目挂载列表查询 |
| `backend/controller/RagKbController.java` | 语义检索 HTTP 入口 |
| `mcp/file-processor.js` | get_file_by_rag 对接模式 |

**AI-dialog Demo 关键文件：**

| 文件 | 核心逻辑 |
|------|----------|
| `app.py` | `/chat` 接口接收消息、调用 DeepSeek、返回 JSON 回复 |
| `chat.html` | 前端消息气泡与发送交互 |

### 1.6 参考文档

| 文档 | 文件序号 |
|------|----------|
| [需求文件]招标文件解析-AI助手对话框 | 322252384713003008 |
| [概要设计]招标文件解析-AI助手对话框 | 322255623713935360 |
| [概要设计]AI智能助手-子 | 321845683371331584 |
| [详细设计]RAG知识库 | 322197526962196480 |
| 业务流程图 / 时序图 / 类图 / ER 图 | 322257048154099712 等 |
| [资料]AI智能助手后端API | 321576339710103552 |
| [资料]AI智能助手招标文件解析技术经验 | 321576338883825664 |

---

## 2. 数据库设计

### 2.1 新增表 <span style="color:red">（新增）</span>

本次在 `ry-vue` 库新增 2 张业务表。主键均使用雪花算法，审计字段与现有 AI 助手表保持一致。

```sql
-- ============================================================
-- 招标文件解析 - AI 助手对话框 DDL
-- 数据库：ry-vue
-- 执行顺序：先 session 后 message
-- ============================================================

USE `ry-vue`;

-- 1. AI 助手会话表
CREATE TABLE `bid_ai_chat_session` (
  `id`               bigint       NOT NULL                COMMENT '主键ID（雪花算法）',
  `project_id`       bigint       NOT NULL                COMMENT '关联投标项目ID',
  `user_id`          bigint       NOT NULL                COMMENT '所属用户ID',
  `parse_result_id`  bigint       DEFAULT NULL            COMMENT '关联解析文件ID，全局对话时为NULL',
  `context_mode`     varchar(16)  NOT NULL DEFAULT 'file' COMMENT '上下文模式：file=当前解析文件，global=全局对话',
  `model_code`       varchar(32)  NOT NULL DEFAULT 'deepseek' COMMENT '模型编码：deepseek/glm/kimi',
  `title`            varchar(200) DEFAULT '新对话'         COMMENT '会话标题，默认首条用户问题摘要',
  `message_count`    int          DEFAULT 0               COMMENT '消息条数',
  `is_valid`         tinyint(1)   DEFAULT 1               COMMENT '是否有效（逻辑删除）',
  `create_user`      bigint       DEFAULT NULL            COMMENT '创建人',
  `create_time`      datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`      bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`      datetime     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `tenant_id`        bigint       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_project` (`user_id`, `project_id`, `is_valid`),
  KEY `idx_parse_result` (`parse_result_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件解析-AI助手会话表';

-- 2. AI 助手消息表
CREATE TABLE `bid_ai_chat_message` (
  `id`           bigint       NOT NULL                COMMENT '主键ID（雪花算法）',
  `session_id`   bigint       NOT NULL                COMMENT '所属会话ID',
  `role`         varchar(16)  NOT NULL                COMMENT '角色：user/assistant',
  `content`      longtext     NOT NULL                COMMENT '消息正文',
  `model_code`   varchar(32)  DEFAULT NULL            COMMENT 'AI回复所用模型（assistant 时有值）',
  `rag_refs`     text         DEFAULT NULL            COMMENT '知识库引用JSON：[{kbName,sourceFile,snippet}]',
  `seq_no`       int          NOT NULL                COMMENT '会话内消息序号，从1递增',
  `is_valid`     tinyint(1)   DEFAULT 1               COMMENT '是否有效',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_seq` (`session_id`, `seq_no`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招标文件解析-AI助手消息表';
```

**表关系：**

- `bid_project` 1:N `bid_ai_chat_session`：按项目隔离会话；
- `bid_parse_result` 0..1:N `bid_ai_chat_session`：file 模式可选关联解析文件；
- `bid_ai_chat_session` 1:N `bid_ai_chat_message`：会话包含有序消息；
- `sys_user` 1:N `bid_ai_chat_session`：用户仅可管理自己的会话（BR-005）。

**rag_refs JSON 约定：**

| 字段 | 说明 |
|------|------|
| kbName | 知识库名称 |
| sourceFile | 来源文件名 |
| snippet | 引用片段摘要（≤200字） |

### 2.2 修改表 <span style="color:yellow">（修改）</span>

本次 **不修改** 已有业务表结构。`bid_parse_result` 已含 `rag_context` 字段（解析阶段 RAG 留痕），对话问答的 RAG 引用写入 `bid_ai_chat_message.rag_refs`，二者职责分离。

**说明**：用户模型偏好优先通过前端 localStorage 记忆；若需跨设备同步，二期可在 `sys_user` 扩展 profile JSON，本次不做。

### 2.3 数据库调研结论

| 表 | 库 | 状态 |
|----|-----|------|
| bid_parse_result | ry-vue | 已存在 **（引用）** |
| project_knowledge_base_mount | ry-vue | 已存在 **（引用）** |
| rag_knowledge_base / rag_knowledge_file | ry-vue | 已存在 **（引用）** |
| bid_ai_chat_session / bid_ai_chat_message | ry-vue | **不存在，需执行 2.1 DDL** |
| ai_session / ai_message | ry-ai-chat | 通用 AI 平台表，**不复用** |

---

## 3. 后端设计

### 3.1 AI 助手对话模块 <span style="color:red">（新增）</span>

#### 3.1.1 类清单

| 类型 | 类名 | 路径 | 职责 |
|------|------|------|------|
| Controller | AiChatController | `ruoyi-admin/.../project/AiChatController.java` | 会话 CRUD、消息查询、流式发送、停止生成 |
| Service | IAiChatOrchestratorService | `ruoyi-system/.../service/` | 问答编排：上下文组装→RAG→模型调用→持久化 |
| ServiceImpl | AiChatOrchestratorServiceImpl | `ruoyi-system/.../service/impl/` | 编排实现 |
| Service | IBidAiChatSessionService | 同上 | 会话 CRUD、标题摘要、逻辑删除 |
| ServiceImpl | BidAiChatSessionServiceImpl | `.../impl/` | 会话业务 |
| Service | IBidAiChatMessageService | 同上 | 消息写入与按会话查询 |
| ServiceImpl | BidAiChatMessageServiceImpl | `.../impl/` | 消息业务 |
| Mapper | BidAiChatSessionMapper | `ruoyi-system/.../mapper/` | 会话数据访问 |
| Mapper | BidAiChatMessageMapper | 同上 | 消息数据访问 |
| Entity | BidAiChatSession | `ruoyi-system/.../domain/` | 会话实体 |
| Entity | BidAiChatMessage | 同上 | 消息实体 |
| DTO | AiChatSendRequest | `.../domain/dto/` | 发送消息请求 |
| DTO | AiChatSessionDTO | 同上 | 创建/重命名会话 |
| VO | AiChatSessionVO | `.../domain/vo/` | 历史列表展示 |
| Component | AiChatModelRouter | `.../component/` | 按 model_code 路由至对应模型客户端 |
| Component | IAiChatModelClient | 同上 | 统一流式对话接口（DeepSeek/GLM/Kimi 实现类） |

**相似类对比：**

| 相似类 | 为何不能复用 |
|--------|-------------|
| `AiAssistantOrchestratorServiceImpl` | 职责为解析/生成/检查批处理编排，非多轮对话与 SSE 流式 |
| `ry-ai-chat` 模块 AiChatService | 通用 AI 平台，无 project/parse_result 上下文、无 RAG 挂载范围限定 |
| `IAiExternalClient` | 仅封装文档解析/生成/检查三类一次性调用，需 **扩展** 或 **新增** 流式 chat 方法 |

#### 3.1.2 接口定义

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | `/ai-assistant/chat/sessions` | 当前用户+项目的历史会话列表 |
| POST | `/ai-assistant/chat/sessions` | 新建会话 |
| PUT | `/ai-assistant/chat/sessions/{id}` | 重命名会话 |
| DELETE | `/ai-assistant/chat/sessions/{id}` | 逻辑删除会话及消息 |
| GET | `/ai-assistant/chat/sessions/{id}/messages` | 查询会话全部消息 |
| POST | `/ai-assistant/chat/send` | 发送消息（SSE 流式响应） |
| POST | `/ai-assistant/chat/stop` | 中止当前生成任务 |

#### 3.1.3 sendMessage — 问答主流程

**输入**：sessionId（可空自动建会话）、projectId、parseResultId、contextMode、modelCode、content  
**输出**：SSE 流式 AI 回复，完成后持久化

```
第1步：校验用户登录与项目访问权限
第2步：校验 contextMode=file 时 parseResultId 必填且 parse_status=parsed，否则返回业务提示
第3步：获取或创建 bid_ai_chat_session，写入 model_code
第4步：持久化用户消息（role=user，seq_no 递增）
第5步：加载会话历史消息（最近 N 条）作为多轮上下文
第6步：若 contextMode=file，读取 bid_parse_result 结构化摘要组装解析上下文
第7步：查询项目已挂载知识库；有挂载则调用 RAG 检索 Top-5 片段，无挂载记录降级标记
第8步：组装业务 System Prompt（角色定义+解析摘要+RAG片段+冲突处理规则+免责声明）
第9步：经 AiChatModelRouter 调用所选模型流式生成
第10步：流式推送至前端；用户中止则保留已生成部分
第11步：持久化 assistant 消息（含 model_code、rag_refs）
第12步：更新 session.message_count、title（首条用户问题截取）、update_time
```

**异常场景：**

- 关联文件未解析 → 阻断发送，提示先完成解析或切换全局模式（BR-002）
- 项目未挂载知识库 → 跳过 RAG，回复中提示可前往挂载（BR-003 降级）
- 解析结果与知识库冲突 → System Prompt 要求以解析结果为准并说明差异（BR-007）
- 模型 API 失败 → SSE 推送错误事件，不写入 assistant 消息

#### 3.1.4 buildParseContext — 解析上下文加载 **（引用编排逻辑）**

**职责**：将 bid_parse_result 关键字段压缩为问答可用的文本摘要。

```
第1步：按 parseResultId 查询解析记录
第2步：提取 project_summary、qualification_req、scoring_criteria、raw_ai_response 中的 riskItems
第3步：拼接为结构化摘要文本（控制总长度避免 Token 溢出）
第4步：返回摘要字符串
```

**复用**：IBidParseResultService.selectBidParseResultById **（引用）**

#### 3.1.5 searchRagForChat — RAG 知识增强 **（引用）**

```
第1步：调用 IAiRagContextService.searchSnippets(projectId, userQuestion)
第2步：内部经 IRagKnowledgeService.searchByProjectMount 限定挂载范围
第3步：将 SearchResultVO 转为 rag_refs 结构供消息存储与前端展示
第4步：无挂载或无命中时返回空列表
```

**复用**：AiRagContextServiceImpl、IRagKnowledgeService **（引用）**

#### 3.1.6 stopGeneration — 中止生成

```
第1步：根据 taskId 查找内存中的 SSE 任务句柄
第2步：中断模型流式连接
第3步：将已生成部分内容作为 assistant 消息持久化
第4步：清理任务注册
```

**新增理由**：流式任务状态需内存 Map 管理，现有 Service 无此能力。

#### 3.1.7 影响分析

| 修改/新增 | 调用方 | 正确性保障 | 影响范围 |
|-----------|--------|-----------|----------|
| AiChatController | 前端 AiChatPanel | 会话按 user_id 隔离；SSE 超时释放连接 | 仅解析页对话 |
| AiChatOrchestratorServiceImpl | AiChatController | 事务仅包裹持久化；流式在事务外 | 不影响解析/生成/检查编排 |
| IAiExternalClient 扩展 chatStream | AiChatModelRouter | 配置化 API Key；失败不脏写消息 | 新增方法，不影响现有 parse/generate/check |

### 3.2 模型路由 <span style="color:red">（新增）</span>

| 类 | 职责 |
|----|------|
| AiChatModelRouter | 根据 model_code 返回 DeepSeek/GLM/Kimi 客户端 |
| DeepSeekChatClient | 调用 DeepSeek OpenAI 兼容流式 API |
| GlmChatClient | 调用智谱 GLM 流式 API |
| KimiChatClient | 调用月之暗面 Kimi 流式 API |

**新增理由**：需求要求三模型切换且切换仅影响后续消息（BR-004）；各模型 endpoint/apiKey 不同，需适配层隔离。

### 3.3 现有类 **（引用）** / **（修改）**

| 类 | 状态 | 说明 |
|----|------|------|
| AiAssistantController | **（引用）** | 解析 CRUD 不变；对话接口独立 AiChatController |
| IBidParseResultService | **（引用）** | 加载解析上下文 |
| IProjectMountService | **（引用）** | 挂载列表 |
| IAiRagContextService | **（引用）** | RAG 片段检索 |
| IAiExternalClient | <span style="color:yellow">（修改）</span> | 新增 chatStream 方法 |
| AiExternalClientImpl | <span style="color:yellow">（修改）</span> | 实现三模型流式调用 |

---

## 4. 前端设计

### 4.1 解析页 <span style="color:yellow">（修改）</span>

**路径**：`src/front/src/views/ai-assistant/parse/index.vue`

| 改造项 | 说明 |
|--------|------|
| 向 AiChatPanel 传参 | projectId、activeFile、parseResult、mountedKbCount |
| 文件切换联动 | selectFile 时通知面板更新 context 选项与 parseResultId |
| 面板展开状态 | aiPanelVisible 保持当次会话记忆（sessionStorage） |

**业务流程：**

```
第1步：页面加载文件列表与 KbMountBar 挂载状态
第2步：展开 AiChatPanel，传入当前 projectId
第3步：用户选中已解析文件 → 面板上下文默认「当前解析文件」
第4步：用户切换左侧文件 → 面板同步更新关联 parseResultId
第5步：发送问题时携带 projectId、parseResultId、contextMode、modelCode
```

### 4.2 AiChatPanel 组件 <span style="color:yellow">（修改）</span>

**路径**：`src/front/src/views/ai-assistant/components/AiChatPanel.vue`

| 改造项 | 说明 |
|--------|------|
| 移除 Mock | 删除对 `@/mock/ai-assistant-chat` 的依赖 |
| Props 扩展 | projectId、parseResultId、parseStatus、activeFileName |
| 上下文下拉 | 「当前解析文件：{fileName}」/「全局对话」二选一 |
| 发送消息 | 调用 sendChatMessage，SSE/EventSource 或 fetch stream 渲染 |
| 停止生成 | 生成中显示停止按钮，调用 stopChatGeneration |
| 历史 Tab | listChatSessions / getChatMessages 加载与恢复 |
| 模型切换 | selectedModel 变更写入 localStorage；发送时传 modelCode |
| 知识引用展示 | assistant 消息若有 ragRefs，气泡底部展示来源标签 |
| 欢迎引导 | 新建对话时展示可帮助方向（废标风险、评分标准等） |

**相似组件**：`views/ai/chat/` 通用 AI 对话页 **（引用 UI 模式）**；业务 props 与 API 路径不同，**不直接复用组件**。

### 4.3 KbMountBar <span style="color:yellow">（修改）</span>

**路径**：`src/front/src/views/ai-assistant/components/KbMountBar.vue`

| 改造项 | 说明 |
|--------|------|
| API 路径统一 | `/project/kb-mount/list` → `/project/mount/list` **（修改）** |
| 向父组件通知 | 可选 emit mounted-count 供 AiChatPanel 展示降级提示 |

### 4.4 API 文件 <span style="color:yellow">（修改）</span>

**路径**：`src/front/src/api/ai-assistant/index.js`（**引用** 已有文件，追加函数）

| 函数 | 路径 | 用途 |
|------|------|------|
| listChatSessions(query) | GET /ai-assistant/chat/sessions | 历史列表 |
| createChatSession(data) | POST /ai-assistant/chat/sessions | 新建会话 |
| renameChatSession(id, title) | PUT /ai-assistant/chat/sessions/{id} | 重命名 |
| deleteChatSession(id) | DELETE /ai-assistant/chat/sessions/{id} | 删除 |
| getChatMessages(sessionId) | GET /ai-assistant/chat/sessions/{id}/messages | 消息列表 |
| sendChatMessage(data) | POST /ai-assistant/chat/send | SSE 流式发送 |
| stopChatGeneration(taskId) | POST /ai-assistant/chat/stop | 中止生成 |
| listProjectKbMounts(projectId) | GET /project/mount/list | 修正挂载路径 **（修改）** |

**为何不新建独立 chatApi.js**：与解析模块同属 `/ai-assistant` 域，保持 api/ai-assistant 单文件出口 **（引用）** 项目惯例。

---

## 5. 接口示例

### 5.1 发送消息（流式）

```
POST /ai-assistant/chat/send
{
  "projectId": "317548345614094336",
  "sessionId": "322259427456929792",
  "parseResultId": "321837256846823424",
  "contextMode": "file",
  "modelCode": "deepseek",
  "content": "该文件的废标风险有哪些？"
}

响应：Content-Type: text/event-stream
data: {"type":"chunk","content":"根据解析结果..."}
data: {"type":"done","messageId":"322259500000000001","ragRefs":[...]}
```

### 5.2 历史会话列表

```
GET /ai-assistant/chat/sessions?projectId=317548345614094336&keyword=废标

响应：{"code":200,"data":[{"id":"...","title":"废标风险分析","modelCode":"deepseek","messageCount":6,"updateTime":"2026-06-08 14:30:00"}]}
```

### 5.3 恢复会话消息

```
GET /ai-assistant/chat/sessions/322259427456929792/messages

响应：{"code":200,"data":[{"role":"user","content":"...","seqNo":1},{"role":"assistant","modelCode":"deepseek","ragRefs":[],"content":"..."}]}
```

### 5.4 未解析文件阻断

```
POST /ai-assistant/chat/send
{"contextMode":"file","parseResultId":"xxx","content":"..."}
// parse_status != parsed

响应：{"code":500,"msg":"请先完成文件解析，或切换为全局对话模式"}
```

---

## 6. 测试

### 6.1 自动化集成测试（Chrome DevTools）

**路径**：`tests/ai-parse-chat.spec.js` **（新增）**

| 场景 | 验证点 |
|------|--------|
| 面板展开/收起 | 不遮挡解析详情；状态 sessionStorage 记忆 |
| 关联文件问答 | 选已解析文件提问，回复含解析内容 |
| 未解析阻断 | 选 parsing/wait 文件发送时提示 |
| RAG 引用 | 有挂载时回复展示知识来源标签 |
| 历史恢复 | 历史 Tab 点击后消息完整加载 |
| 模型切换 | 切换后新消息 model 标识变化，历史不变 |

### 6.2 自动化接口测试（Pytest）

**路径**：`pytest/test_ai_parse_chat.py` **（新增）**

| 用例 | 验证点 |
|------|--------|
| 会话 CRUD | 创建/重命名/删除/用户隔离 |
| send 未解析阻断 | contextMode=file 且非 parsed 返回错误 |
| send 全局模式 | 无 parseResultId 可正常回复 |
| RAG 降级 | 无挂载项目 rag_refs 为空 |
| stop | 中止后部分 content 已持久化 |

**执行**：`pytest pytest/test_ai_parse_chat.py`

### 6.3 人工业务测试

| 场景 | 验证点 |
|------|--------|
| 多轮追问 | 上下文连贯，结合解析与 RAG |
| 切换左侧文件 | file 模式下问答依据同步切换 |
| 刷新页面 | 当前会话消息可恢复 |
| 上级只读角色 | 项目经理仅可查看历史，不可发送 |
| 免责声明 | 涉及参标决策时附加人工判断提示 |

---

## 7. 开发任务

| 任务 | 优先级 | 依赖 |
|------|--------|------|
| 执行 2.1 DDL（bid_ai_chat_*） | P0 | — |
| Entity/Mapper/Service/Controller 全链路 | P0 | DDL |
| IAiChatOrchestratorService + 模型路由 | P0 | IAiExternalClient 扩展 |
| AiChatPanel Mock→真实 API + SSE | P0 | 后端 send 接口 |
| parse/index.vue 上下文联动 | P0 | AiChatPanel props |
| KbMountBar API 路径修正 | P0 | ProjectMountController |
| 历史 Tab 完整功能 | P0 | 会话 CRUD |
| 停止生成 | P1 | SSE 任务管理 |
| Pytest + E2E | P1 | 全部 |

---

## 8. 附录

### 8.1 状态与枚举

| 域 | 字段/取值 | 说明 |
|----|-----------|------|
| context_mode | file / global | 当前文件 / 全局对话 |
| model_code | deepseek / glm / kimi | 三模型 |
| parse_status（阻断） | parsed 才可 file 模式 | 见 BR-002 |
| role | user / assistant | 消息角色 |

### 8.2 业务规则映射

| 规则 | 设计落点 |
|------|----------|
| BR-001 | 权限与解析模块一致，AiChatController 复用登录态 |
| BR-002 | sendMessage 第2步校验 parse_status |
| BR-003 | searchRagForChat 限定 project 挂载库 |
| BR-004 | 消息表 model_code 按条记录；切换不影响历史 |
| BR-005 | 会话查询带 user_id 条件 |
| BR-006 | System Prompt 附加免责声明 |
| BR-007 | Prompt 冲突处理指令 |

### 8.3 权限矩阵（摘要）

| 角色 | 发起对话 | 查看自己的历史 | 查看他人历史 |
|------|----------|----------------|--------------|
| 投标专员 | ✓ | ✓ | ✗ |
| 项目经理 | ✗ | ✗ | ✓（只读，本部门项目） |
| 审核人员 | ✗ | ✗ | ✓（只读） |
| 系统管理员 | ✗ | ✗ | ✗（模块维护） |

### 8.4 Demo 解压位置（供开发参考）

- RAG Demo：`E:\Code\bid_cost\download\ai-chat-dialog-demo\rag-demo-extracted\`
- AI-dialog Demo：`E:\Code\bid_cost\download\ai-chat-dialog-demo\ai-dialog-extracted\`

---

*文档版本：v1.0 | 创建日期：2026-06-08 | 需求ID：321585411045937152 | 业务范围：招标文件解析-AI助手对话框*
