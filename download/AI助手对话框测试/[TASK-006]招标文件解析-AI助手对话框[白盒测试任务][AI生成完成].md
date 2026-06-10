# [TASK-006]招标文件解析-AI助手对话框[白盒测试任务][AI生成完成]

## 一、任务概述

对 AI 助手对话模块（前端 `AiChatPanel` + 后端 `AiChatOrchestratorServiceImpl`）进行白盒代码审查，结合 find-bugs 方法论检查安全性、业务逻辑与代码质量。

**需求ID**：321585411045937152  
**审查范围**：TASK-001~004 交付的全部对话相关代码  
**审查日期**：2026-06-08

---

## 二、审查文件清单

| 层级 | 文件 | 审查状态 |
|------|------|----------|
| 前端组件 | `src/front/src/views/ai-assistant/components/AiChatPanel.vue` | 已完整阅读 |
| 前端工具 | `src/front/src/utils/ai-chat-sse.js` | 已完整阅读 |
| 前端 API | `src/front/src/api/ai-assistant/index.js` | 已抽样核对 |
| 后端编排 | `AiChatOrchestratorServiceImpl.java` | 已完整阅读 |
| 后端控制器 | `AiChatController.java` | 已抽样核对 |
| 后端会话/消息 | `BidAiChatSessionServiceImpl.java`、`BidAiChatMessageServiceImpl.java` | 已抽样核对 |
| 模型路由 | `AiChatModelRouter.java`、`AbstractAiChatModelClient.java` | 已抽样核对 |
| 测试 | `pytest/tests/test_ai_parse_chat.py` | 已完整阅读 |

---

## 三、架构评价

### 3.1 分层合理性 ✓

- Controller → Orchestrator → Session/Message Service → Mapper，符合 RuoYi 惯例
- SSE 写入通过 `AiChatEventWriter` 解耦，system 层不依赖 webmvc
- RAG/解析能力复用 `IRagKnowledgeService`、`IBidParseResultService`，无重复实现

### 3.2 业务规则落点 ✓

| 规则 | 前端 | 后端 |
|------|------|------|
| BR-002 未解析阻断 | `handleSend` 预校验 parseStatus | `validateParseContext` 二次校验 |
| BR-003 RAG 范围 | 挂载条 + rag-tip 提示 | `searchRagForChat` → `searchByProjectMount` |
| BR-004 模型切换 | localStorage 记忆 | 每条消息独立 model_code |
| BR-005 用户隔离 | 不传他人 sessionId | 全部接口带 userId 校验 |
| BR-006 免责声明 | 输入区固定文案 | `buildSystemPrompt` 指令 |
| BR-007 冲突处理 | — | System Prompt 规则 |

**评价**：前后端双重校验 parseStatus 设计合理，防御纵深良好。

---

## 四、Find-Bugs 审查结果

### 4.1 安全检查清单

| 检查项 | 结论 |
|--------|------|
| SQL 注入 | ✓ MyBatis 参数绑定，无拼接 |
| IDOR | ✓ 会话/消息/中止均校验 userId（test_09 验证） |
| 认证 | ✓ SSE fetch 携带 Bearer Token |
| CSRF | 低风险（JWT 无 Cookie 会话） |
| DoS | ✓ SSE 120s 超时；Mock 流式有间隔 |
| 竞态 | stop 使用 AtomicBoolean，可接受 |
| 信息泄露 | ✓ 模型 API 错误做通用提示 |

### 4.2 发现问题

#### 问题 1：AI 消息 v-html 未消毒

- **File**: `AiChatPanel.vue:98`
- **严重度**: Medium
- **问题**: `formatContent` 仅将 `\n` 转 `<br>`，assistant 消息通过 `v-html` 渲染。若后端/Mock 返回含 `<script>` 的 content，存在 XSS 风险。
- **证据**: `formatContent` 无 DOMPurify 或 escape；当前 Mock 输出含 `**markdown**` 但未转义 HTML 标签。
- **建议**: 引入 DOMPurify 白名单消毒，或改用 markdown 渲染器（如 marked + sanitize）。
- **当前风险**: Mock/自研后端可控，短期可接受；接入真实大模型后需修复。

#### 问题 2：上级角色只读未实现

- **File**: `AiChatController.java` / 权限配置
- **严重度**: Low（需求范围外延期项）
- **问题**: 需求文档 TC-031/032 要求项目经理/审核人员只读查看他人对话，当前接口仅 userId 隔离，无部门只读 API。
- **证据**: TASK-004 接口差异记录已标注；UI 未做角色差异化。
- **建议**: 后续迭代增加 `GET /sessions/readonly` 及前端 `readOnly` prop。

#### 问题 3：AiChatPanel 单文件过大

- **File**: `AiChatPanel.vue`（约 1700 行）
- **严重度**: Low（可维护性）
- **问题**: 模板/样式/逻辑/会话管理/SSE 回调耦合于单 SFC。
- **建议**: 抽取 `useAiChatSession` composable 或拆分子组件（HistoryList、MessageList）。

#### 问题 4：stop 后空 content 边界

- **File**: `AiChatOrchestratorServiceImpl.java:202-208`
- **严重度**: Low
- **问题**: `onComplete` 中 `if (StringUtils.hasText(content))` 才持久化；若 stop 发生在首个 chunk 前，assistant 消息可能不入库。
- **证据**: test_07 在 start 后立即 stop 仍通过（Mock 有 chunk）；极端边界未覆盖。
- **建议**: stop 回调中显式 flush `contentBuffer`，即使为空也写入占位或删除 assistant 占位。

---

## 五、代码质量评价

### 5.1 引用与依赖 ✓

- 前端 API 路径与后端 Controller 一致（7 个 chat 接口 + mount/list）
- 雪花 ID 全程字符串传递（`String(res.data)`、`String(item.id)`）
- 无循环依赖或跨层违规引用

### 5.2 可简化点

| 位置 | 建议 |
|------|------|
| `parseSseBuffer` | 逻辑清晰，无需抽象 |
| `buildChatHistory` | 已限制 MAX_HISTORY=20，合理 |
| 双端 parseStatus 校验 | 可保留（前端 UX + 后端安全） |

### 5.3 无垃圾代码

- Mock 文件 `ai-assistant-chat.js` 已无引用，可后续清理（非阻塞）
- 未发现 dead code 或未使用 import（编译已通过）

---

## 六、测试覆盖映射

| 白盒关注点 | 自动化验证 |
|------------|------------|
| 会话 CRUD | test_01~03, test_10 |
| 未解析阻断 | test_04 + UI TC-016 |
| 全局模式 | test_05 |
| RAG 降级 | test_06 + UI TC-020 |
| 停止生成 | test_07 |
| 用户隔离 | test_09 |
| SSE Token | ai-chat-sse.js 手动审查 |

---

## 七、审查结论

| 维度 | 结论 |
|------|------|
| 安全性 | **基本达标**，1 项 Medium（XSS 消毒）建议下迭代修复 |
| 业务逻辑 | **正确**，BR-001~007 均有落点 |
| 代码结构 | **良好**，单文件过大为唯一结构债务 |
| 上线建议 | **可上线**；XSS 消毒与只读角色为后续优化项 |

---

## 八、修复建议优先级

| 优先级 | 项 | 工作量 |
|--------|-----|--------|
| P1 | assistant 消息 HTML 消毒（DOMPurify） | 0.5d |
| P2 | 项目经理只读 API + 前端 readOnly | 2d |
| P3 | AiChatPanel 拆分 composable | 1d |
| P4 | stop 空 content 边界处理 | 0.5d |
| P5 | 删除未引用 mock 文件 | 0.1d |

---

*文档版本：v1.0 | 2026-06-08*
