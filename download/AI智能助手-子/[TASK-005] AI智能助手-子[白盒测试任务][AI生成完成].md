# [TASK-005] AI智能助手-子[白盒测试任务][AI生成完成]

## 一、审查范围

| 层级 | 文件 |
|------|------|
| 前端页面 | parse/generate/check/index.vue |
| 前端工具 | request.js、ai-assistant-mapper.js |
| 前端 API | api/ai-assistant/index.js |
| 后端编排 | AiAssistantOrchestratorServiceImpl.java |
| 后端接口 | AiAssistantController.java |
| 配置 | JacksonConfig.java |

---

## 二、find-bugs 审查结论

### 2.1 已修复问题

| 文件 | 严重度 | 问题 | 修复 |
|------|--------|------|------|
| request.js | **高** | axios 默认 `transformResponse` 含 `JSON.parse`，在 `parseJsonSafely` 之前将 19 位雪花 ID 转为 Number 丢精度，导致 decision/recommend/execute 等接口传错 ID | 设置 `axios.defaults.transformResponse = []`，仅实例级安全解析 |
| parse/index.vue | 中 | `loadFiles` 展开 `...item` 未强制 `id`/`projectId` 为字符串 | 映射时 `String(item.id)` |

### 2.2 无安全问题（已核查）

| 检查项 | 结论 |
|--------|------|
| SQL 注入 | MyBatis 参数绑定，编排层无拼接 SQL |
| XSS | Vue 模板默认转义，无 v-html 注入点 |
| 路径遍历 | 导出接口使用服务端生成内容，无用户路径入参 |
| 鉴权 | 接口走 RuoYi Security，需登录 Token |
| CSRF | JWT 无状态，POST 需 Bearer |

### 2.3 待关注项（未改代码，记录备查）

| 文件 | 严重度 | 说明 | 建议 |
|------|--------|------|------|
| generate/index.vue | 中 | `startGenerate` 未返回 taskId，依赖 list 回查最新任务，并发下有竞态 | 后端 POST /generate 返回 id |
| KbMountBar.vue | 低 | `/project/kb-mount/list` 未实现时降级 localStorage | 后端补齐挂载 API |
| AiExternalClientImpl | 低 | Mock AI，生产需替换真实 HTTP 客户端 | 配置化 endpoint |
| AiRagContextServiceImpl | 低 | 关键词检索降级，非向量 RAG | 接入 Milvus |
| check/index.vue | 低 | `mapCheckDimensions` 仅 3 维时未补全六维占位 | 编排 Mock 补全或前端默认卡片 |
| 多条 parsing 僵尸记录 | 低 | 测试库多条 parse_status=parsing 未完结 | 定时任务或手动清理 |

---

## 三、架构与代码质量评审

### 3.1 引用合理性 ✅

- 前后端分层清晰：Controller → Orchestrator → Domain Service → Mapper
- 前端 `ai-assistant-mapper.js` 集中字段映射，避免三页重复 transform
- 组件拆分合理：Check/Generate 页为编排器 + 子组件

### 3.2 可简洁性 ⚠️

- `parse/index.vue` 空行过多（每行双换行），可读性下降，建议格式化收敛
- `check/index.vue` 与 `generate/index.vue` 中 `loadFileOptions`/`loadProjects` 错误处理均为静默 `catch`，可提取统一 `safeList` 工具（非必须）

### 3.3 更优方案建议

1. **ID 全链路字符串**：后端 JacksonConfig 已配置 Long→String，但运行 jar 需重新编译部署；前端 `parseJsonSafely` 为双保险
2. **生成任务创建**：`executeGenerate` 应返回 `generateTaskId`，前端避免 list 回查
3. **检查页 watch selectedFile**：切换文件即 load，合理；可增加 debounce 防连点

### 3.4 垃圾代码排查 ✅

- `mock/ai-assistant-parse.js`、`mock/ai-assistant-check.js` 未被页面引用，可后续清理
- `AiChatPanel` 保留 Mock 符合任务边界（对话接口未开发）
- 无死代码分支、无硬编码密钥

---

## 四、编排服务核心逻辑核查

| 方法 | 状态机 | 事务 | 业务约束 |
|------|--------|------|----------|
| executeParse | parsing→parsed/failed | @Transactional | 解析中防重复 |
| executeGenerate | generating→completed | @Transactional | 校验 parsed 前置 |
| executeCheck | checking→completed | @Transactional | 校验 parse_result_id |
| submitBidDecision | bid/abandon 回写 | @Transactional | 更新项目状态 |
| submitCheckApproval | 高危问题阻断 | @Transactional | 对接 IApprovalFlowService |

---

## 五、测试验证

| 验证项 | 结果 |
|--------|------|
| npm run build:prod（TASK-004 已验） | 历史通过 |
| pytest test_ai_assistant_api.py | 2/2 通过 |
| Chrome DevTools 三页主流程 | 见 UI 测试报告 |
| ID 修复后检查页重新检查 | 82 分、六维、问题列表正常 |

---

## 六、总结

| 维度 | 评级 | 说明 |
|------|------|------|
| 安全性 | 良好 | 无注入/XSS/越权高危项 |
| 正确性 | 良好（修复后） | 雪花 ID 为唯一高优缺陷，已修复 |
| 可维护性 | 良好 | 映射层与编排层分离得当 |
| 可扩展性 | 良好 | IAiExternalClient / IAiRagContextService 可替换 |

**白盒审查结论**：修复 BUG-001/BUG-002 后，代码达到可发布标准；建议重编译后端 jar 使 JacksonConfig 生效，并复测 E2E 闭环。

---

*完成时间：2026-06-07*
