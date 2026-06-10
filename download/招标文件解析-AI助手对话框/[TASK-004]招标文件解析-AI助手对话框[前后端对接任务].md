# [TASK-004] 招标文件解析-AI助手对话框 — 前后端对接任务

## 要做什么？

静态前端已完成 AiChatPanel UI 与 Mock 数据（见静态前端文档），本任务将 Mock 替换为真实 API，完成解析页上下文联动、KbMountBar 路径修正、SSE 流式对话对接。

**前端现状**：AiChatPanel、parse/index.vue、KbMountBar 已落地，当前依赖 `@/mock/ai-assistant-chat`，需对接后端 `/ai-assistant/chat/*` 接口。

---

## 页面与组件清单

### parse/index.vue（修改）

**路径**：`src/front/src/views/ai-assistant/parse/index.vue`

| 改造项 | 作用 |
|--------|------|
| 向 AiChatPanel 传参 | 传递 projectId、activeFile、parseResult、mountedKbCount |
| 文件切换联动 | selectFile 时通知面板更新 context 选项与 parseResultId |
| 面板展开状态 | aiPanelVisible 保持当次会话记忆（sessionStorage） |

**业务流程：**

| 步骤 | 作用 |
|------|------|
| 第1步 | 页面加载文件列表与 KbMountBar 挂载状态 |
| 第2步 | 展开 AiChatPanel，传入当前 projectId |
| 第3步 | 用户选中已解析文件 → 面板上下文默认「当前解析文件」 |
| 第4步 | 用户切换左侧文件 → 面板同步更新关联 parseResultId |
| 第5步 | 发送问题时携带 projectId、parseResultId、contextMode、modelCode |

### AiChatPanel.vue（修改）

**路径**：`src/front/src/views/ai-assistant/components/AiChatPanel.vue`

| 改造项 | 作用 |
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

### KbMountBar.vue（修改）

**路径**：`src/front/src/views/ai-assistant/components/KbMountBar.vue`

| 改造项 | 作用 |
|--------|------|
| API 路径统一 | `/project/kb-mount/list` → `/project/mount/list` |
| 向父组件通知 | 可选 emit mounted-count 供 AiChatPanel 展示降级提示 |

### api/ai-assistant/index.js（修改）

**路径**：`src/front/src/api/ai-assistant/index.js`（引用已有文件，追加函数）

| 函数 | 路径 | 作用 |
|------|------|------|
| listChatSessions(query) | GET /ai-assistant/chat/sessions | 历史列表 |
| createChatSession(data) | POST /ai-assistant/chat/sessions | 新建会话 |
| renameChatSession(id, title) | PUT /ai-assistant/chat/sessions/{id} | 重命名 |
| deleteChatSession(id) | DELETE /ai-assistant/chat/sessions/{id} | 删除 |
| getChatMessages(sessionId) | GET /ai-assistant/chat/sessions/{id}/messages | 消息列表 |
| sendChatMessage(data) | POST /ai-assistant/chat/send | SSE 流式发送 |
| stopChatGeneration(taskId) | POST /ai-assistant/chat/stop | 中止生成 |
| listProjectKbMounts(projectId) | GET /project/mount/list | 修正挂载路径 |

---

## 对接后端接口

| 方法 | 路径 | 前端用途 |
|------|------|----------|
| GET | /ai-assistant/chat/sessions | 历史 Tab 列表与搜索 |
| POST | /ai-assistant/chat/sessions | 新建对话 |
| PUT | /ai-assistant/chat/sessions/{id} | 重命名对话 |
| DELETE | /ai-assistant/chat/sessions/{id} | 删除对话 |
| GET | /ai-assistant/chat/sessions/{id}/messages | 恢复历史消息 |
| POST | /ai-assistant/chat/send | 发送问题（SSE 流式） |
| POST | /ai-assistant/chat/stop | 停止生成 |
| GET | /project/mount/list | KbMountBar 挂载列表 |

---

## 业务规则对接

| 规则 | 前端落点 |
|------|----------|
| BR-002 | 未解析文件发送时展示后端返回提示 |
| BR-003 | 无挂载时展示降级引导 |
| BR-004 | 模型切换仅影响后续发送，历史消息保留原 model 标识 |
| BR-006 | 展示 AI 免责声明 |
| BR-007 | 展示 ragRefs 知识来源标签 |

---

## 引用组件（不修改）

| 组件 | 说明 |
|------|------|
| views/ai/chat/ 通用 AI 对话页 | 引用 UI 模式，不直接复用组件 |
