# [TASK-003] 招标文件解析-AI助手对话框 — 接口测试完成报告

## 一、任务概述

依据 `[TASK-003] 接口测试任务` 与 `[接口文档]AI助手对话接口`，使用 pytest 完成 AI 助手对话模块（`/ai-assistant/chat`）自动化接口测试开发、执行与报告生成。

## 二、测试文件

| 文件 | 说明 |
|------|------|
| `pytest/tests/test_ai_parse_chat.py` | AI 助手对话接口测试主文件（新增） |
| `pytest/test_utils.py` | 补充 SSE 流式请求与 `find_session_by_title` 工具函数 |
| `pytest/report/[测试报告]AI助手对话接口测试.html` | 自包含 HTML 测试报告 |

**执行命令**：

```bash
cd pytest
pytest tests/test_ai_parse_chat.py -v
pytest tests/test_ai_parse_chat.py -v --html=report/[测试报告]AI助手对话接口测试.html --self-contained-html
```

## 三、用例覆盖

### 3.1 会话 CRUD

| 用例 | 接口 | 验证方式 |
|------|------|----------|
| 会话创建 | POST /sessions | 创建后列表回读 assert 比对 id/title/modelCode/contextMode |
| 会话列表查询 | GET /sessions | keyword 搜索命中；结构校验 |
| 会话重命名 | PUT /sessions/{id} | 修改后列表回读 assert 比对 title |
| 会话删除 | DELETE /sessions/{id} | 列表不可见；消息查询失败 |

### 3.2 发送消息

| 用例 | 场景 | 验证方式 |
|------|------|----------|
| send 未解析阻断 | file 模式 + parseStatus=parsing | SSE type=error；消息数不变 |
| send 全局模式 | contextMode=global | SSE start→done；消息 user+assistant，seqNo 递增 |
| RAG 降级 | 项目无挂载知识库 | done 事件 ragRefs 为空 |
| stop 中止生成 | start 后立即 stop | assistant 消息 content 为已生成部分 |

### 3.3 其他

| 用例 | 验证方式 |
|------|----------|
| 消息列表查询 | GET /sessions/{id}/messages 字段完整性 |
| 用户隔离 | ry 用户访问 admin 会话返回无权/不存在 |

## 四、测试数据策略

- 使用 `unique_suffix()` 生成唯一后缀，避免重复运行 ID/标题冲突。
- send 相关用例使用库内真实项目 ID `1002`（`bid_project` 已存在），避免 `listMounted` 抛出「项目不存在」。
- 解析阻断用例通过 POST `/ai-assistant/parse` 创建 `parseStatus=parsing` 记录。

## 五、执行结果

| 指标 | 结果 |
|------|------|
| 用例总数 | 10 |
| 通过 | 10 |
| 失败 | 0 |
| 耗时 | 约 3.3s |

## 六、被测接口清单

| 方法 | 路径 |
|------|------|
| GET | /ai-assistant/chat/sessions |
| POST | /ai-assistant/chat/sessions |
| PUT | /ai-assistant/chat/sessions/{id} |
| DELETE | /ai-assistant/chat/sessions/{id} |
| GET | /ai-assistant/chat/sessions/{id}/messages |
| POST | /ai-assistant/chat/send |
| POST | /ai-assistant/chat/stop |

---

*文档版本：v1.0 | 2026-06-08*
