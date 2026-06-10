# [TASK-004]招标文件解析-AI助手对话框[接口联调][AI生成完成]

## 一、任务概述

将招标文件解析页 `AiChatPanel` 从 Mock 数据切换为真实后端 `/ai-assistant/chat/*` 接口，完成 SSE 流式对话、历史会话 CRUD、解析上下文联动及 KbMountBar 挂载路径修正。

**需求ID**：321585411045937152  
**编译验证**：`npm run build:prod` 通过（exit 0）

---

## 二、Demo 参考分析

### 2.1 解压目录

| Demo | 解压路径 |
|------|----------|
| AI-dialog-demo (308570763120037888) | `E:\Code\bid_cost\download\ai-chat-integration-demo\ai-dialog-extracted\ai-demo\` |

### 2.2 Demo 文件与核心逻辑

| 文件 | 核心逻辑 |
|------|----------|
| `app.py` | FastAPI `/api/chat` 接收 messages，调用 DeepSeek `/chat/completions`，支持 tool_call 多轮 |
| `chat.html` | 前端消息气泡、发送交互、配置面板 |
| `requirements.txt` | Python 依赖（fastapi/httpx/uvicorn） |

### 2.3 与本次任务关联性

- **参考**：`chat.html` 的消息列表渲染与发送/停止交互模式。
- **差异**：本任务使用 Java Spring SseEmitter + fetch 流式解析，非 Demo 的 JSON 一次性返回。
- **未引入**：Demo 中的 chrome-devtools MCP 进程管理。

---

## 三、修改文件清单

| 文件 | 类型 | 说明 |
|------|------|------|
| `src/front/src/utils/ai-chat-sse.js` | 新增 | SSE fetch 流解析工具 |
| `src/front/src/api/ai-assistant/index.js` | 修改 | 追加 7 个 chat API；挂载路径改为 `/project/mount/list` |
| `src/front/src/views/ai-assistant/components/AiChatPanel.vue` | 修改 | 移除 Mock，对接 SSE/会话/历史/RAG 引用 |
| `src/front/src/views/ai-assistant/parse/index.vue` | 修改 | 向面板传 projectId/parseResultId 等；sessionStorage 记忆展开 |
| `src/front/src/views/ai-assistant/components/KbMountBar.vue` | 修改 | API 路径修正；emit `mounted-change` |

### 移除 Mock 依赖

- `AiChatPanel.vue` 不再引用 `@/mock/ai-assistant-chat`
- Mock 文件 `ai-assistant-chat.js` 保留（未被引用，可供其他页面参考，后续可删除）

---

## 四、接口对齐核对

| 方法 | 路径 | 前端函数 | 入参 | 出参 | 状态 |
|------|------|----------|------|------|------|
| GET | /ai-assistant/chat/sessions | listChatSessions | projectId, keyword | data[] 会话 VO | ✓ 对齐 |
| POST | /ai-assistant/chat/sessions | createChatSession | projectId, parseResultId, contextMode, modelCode, title | data=sessionId | ✓ 对齐 |
| PUT | /ai-assistant/chat/sessions/{id} | renameChatSession | title | code | ✓ 对齐 |
| DELETE | /ai-assistant/chat/sessions/{id} | deleteChatSession | - | code | ✓ 对齐 |
| GET | /ai-assistant/chat/sessions/{id}/messages | getChatMessages | - | data[] 消息 VO | ✓ 对齐 |
| POST | /ai-assistant/chat/send | streamChatSend (fetch SSE) | sessionId, projectId, parseResultId, contextMode, modelCode, content | SSE events | ✓ 对齐 |
| POST | /ai-assistant/chat/stop | stopChatGeneration | taskId | code | ✓ 对齐 |
| GET | /project/mount/list | listProjectKbMounts | projectId | data[] MountVO | ✓ 对齐（原错误路径 `/project/kb-mount/list` 已修正） |

**字段命名**：前后端均使用驼峰（projectId、parseResultId、modelCode、contextMode、ragRefs 等）。

---

## 五、接口差异记录（缺/多）

### 5.1 前端需要但后端尚未提供

| 接口 | 说明 |
|------|------|
| 无 | 本次对接范围内 8 个接口均已实现且路径一致 |

### 5.2 后端已有但本次前端未对接

| 接口 | 说明 |
|------|------|
| GET /project/mount/available | 可选知识库列表（挂载管理页使用，非 AiChatPanel 范围） |
| POST /project/mount | 挂载操作（知识库管理页） |
| DELETE /project/mount | 取消挂载（知识库管理页） |

### 5.3 需求文档提及但本期未实现

| 能力 | 说明 |
|------|------|
| 项目经理/审核人员只读查看他人对话 | 需求角色权限表中有描述，后端会话接口当前仅 userId 隔离，无部门只读 API |

---

## 六、业务规则落点

| 规则 | 前端实现 |
|------|----------|
| BR-002 | file 模式发送前校验 parseStatus=parsed |
| BR-003 | mountedKbCount=0 时展示 RAG 降级引导 |
| BR-004 | 模型切换写 localStorage，历史消息保留原 modelCode 展示 |
| BR-005 | 会话/消息由后端 userId 隔离 |
| BR-006 | 输入区上方免责声明 |
| BR-007 | assistant 消息底部 ragRefs 标签 |

---

## 七、Find-Bugs 自检摘要

| 检查项 | 结论 |
|--------|------|
| XSS | 用户消息改用 `{{ }}` 文本渲染；AI 消息 v-html 仅展示后端内容 |
| IDOR | 依赖后端 userId 校验，前端不传他人 sessionId |
| Token | SSE fetch 携带 Authorization Bearer |
| 精度 | projectId/sessionId 全程字符串传递 |
| DoS | 无前端无限循环；停止按钮调用 /stop |

未发现需阻断上线的 Critical/High 问题。

---

*文档版本：v1.0 | 2026-06-08*
