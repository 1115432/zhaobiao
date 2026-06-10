# [TASK-003][RAG知识库 - 接口测试任务][接口测试][AI生成完成]

## 一、任务概述

对 RAG 知识库模块后端接口完成 Pytest 集成测试，覆盖知识库 CRUD、容量查询、文件上传与格式校验、语义检索、MCP 检索、项目挂载/卸载及知识子库语义检索。

## 二、交付物

| 文件 | 说明 |
|------|------|
| `pytest/tests/test_rag_knowledge.py` | 主测试类，26 条用例 |
| `pytest/test_utils.py` | 扩展上传、知识库/文件查找工具 |
| `pytest/client.py` | 扩展 multipart 上传方法 |
| `pytest/report/[测试报告]RAG知识库接口测试.html` | HTML 测试报告 |

## 三、测试执行结果

- **执行命令**：`pytest tests/test_rag_knowledge.py -v --html=report/[测试报告]RAG知识库接口测试.html --self-contained-html`
- **结果**：26 passed / 0 failed
- **耗时**：约 1.16s

## 四、覆盖模块与用例数

| 模块 | 用例编号 | 覆盖能力 |
|------|----------|----------|
| 容量 | test_01 | 查询 totalCapacity/usedCapacity/usedPercent |
| 知识库 CRUD | test_02 ~ test_07、test_24 ~ test_25 | 增、查、改、删、列表、重名校验、全局库创建 |
| 知识文件 | test_08 ~ test_11、test_22 ~ test_23 | 上传、非法格式、列表、重解析、删除 |
| 语义检索 | test_12 ~ test_13 | 空关键词拒绝、单库检索 |
| 项目挂载 | test_14 ~ test_17、test_20 ~ test_21 | 挂载、去重、列表、可挂载列表、卸载、MCP 范围 |
| MCP 检索 | test_18、test_21 | POST /rag/kb/mcp/search |
| 知识子库检索 | test_19 | GET /knowledge/semantic-search |

## 五、实现要点

1. 遵循 `[资料]自动测试用例编写规范.md`：中文注释、→/← 请求响应打印、assert 逐字段回读比对。
2. 使用 `unique_suffix()` 生成唯一知识库名称，避免重复运行数据冲突。
3. 新增/修改后通过列表或详情接口回读，对写入字段逐一 assert 验证。
4. multipart 上传绕过 session 默认 JSON Content-Type，确保 Spring 正确识别文件上传。
5. MCP 检索请求体使用 `keywords` 数组与 `project_id` 字段，与后端 DTO 一致。

## 六、已知限制

- TC-API-FILE-03（容量 100% 阻断上传）未纳入自动化，需模拟满容量环境。
- 语义/MCP 检索结果依赖 Milvus 与向量化完成度，用例校验响应结构，允许无命中空列表。
- `/knowledge/semantic-search` 实际参数为 `projectId`，与部分文档中的 `itemType` 描述不一致，用例按实现为准。
