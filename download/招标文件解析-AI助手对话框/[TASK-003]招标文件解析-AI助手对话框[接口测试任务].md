# [TASK-003] 招标文件解析-AI助手对话框 — 接口测试任务

## 要做什么？

新增 Pytest 自动化接口测试，覆盖会话 CRUD、发送消息业务校验、RAG 降级、停止生成等场景。

**测试文件路径**：`pytest/test_ai_parse_chat.py`（新增）

**执行命令**：`pytest pytest/test_ai_parse_chat.py`

---

## 测试模块与用例

### 模块：会话 CRUD

| 用例名称 | 测试目的 |
|----------|----------|
| 会话创建 | 验证 POST /ai-assistant/chat/sessions 可创建会话并返回 sessionId |
| 会话重命名 | 验证 PUT /ai-assistant/chat/sessions/{id} 可更新 title |
| 会话删除 | 验证 DELETE /ai-assistant/chat/sessions/{id} 逻辑删除会话及消息 |
| 用户隔离 | 验证用户 A 无法访问用户 B 的会话列表与消息 |

### 模块：发送消息 — 未解析阻断

| 用例名称 | 测试目的 |
|----------|----------|
| send 未解析阻断 | 验证 contextMode=file 且 parse_status 非 parsed 时返回错误，提示先完成解析或切换全局模式 |

### 模块：发送消息 — 全局模式

| 用例名称 | 测试目的 |
|----------|----------|
| send 全局模式 | 验证 contextMode=global 且无 parseResultId 时可正常回复 |

### 模块：RAG 降级

| 用例名称 | 测试目的 |
|----------|----------|
| RAG 降级 | 验证无挂载知识库的项目发送消息后 rag_refs 为空 |

### 模块：停止生成

| 用例名称 | 测试目的 |
|----------|----------|
| stop | 验证 POST /ai-assistant/chat/stop 中止后已生成部分内容已持久化到 bid_ai_chat_message |

---

## 数据库交互验证点

| 用例 | 数据库验证 |
|------|-----------|
| 会话创建 | bid_ai_chat_session 新增记录，user_id、project_id 正确 |
| 会话删除 | bid_ai_chat_session.is_valid=0，关联 bid_ai_chat_message 同步逻辑删除 |
| send 成功 | bid_ai_chat_message 写入 user 与 assistant 两条，seq_no 递增 |
| send 未解析阻断 | bid_ai_chat_message 无新增记录 |
| stop | bid_ai_chat_message 存在 assistant 消息，content 为已生成部分 |

---

## 接口清单（被测）

| 方法 | 路径 |
|------|------|
| GET | /ai-assistant/chat/sessions |
| POST | /ai-assistant/chat/sessions |
| PUT | /ai-assistant/chat/sessions/{id} |
| DELETE | /ai-assistant/chat/sessions/{id} |
| GET | /ai-assistant/chat/sessions/{id}/messages |
| POST | /ai-assistant/chat/send |
| POST | /ai-assistant/chat/stop |
