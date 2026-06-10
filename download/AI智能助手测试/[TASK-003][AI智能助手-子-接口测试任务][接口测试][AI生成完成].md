# [TASK-003][AI智能助手-子-接口测试任务][接口测试][AI生成完成]

## 一、任务概述

对 AI 智能助手模块后端六大子模块（parse / generate / check / deviation / compliance / risk）完成 Pytest 接口集成测试，覆盖增删改查、状态变更、批量新增、条件查询与审核流程。

## 二、交付物

| 文件 | 说明 |
|------|------|
| `pytest/tests/test_ai_assistant.py` | 主测试类，38 条用例 |
| `pytest/test_utils.py` | 请求日志、唯一后缀、列表查找工具 |
| `pytest/report/[测试报告]AI智能助手接口测试.html` | HTML 测试报告 |

## 三、测试执行结果

- **执行命令**：`pytest tests/test_ai_assistant.py -v --html=report/[测试报告]AI智能助手接口测试.html --self-contained-html`
- **结果**：38 passed / 0 failed
- **耗时**：约 0.82s

## 四、覆盖模块与用例数

| 模块 | 用例编号 | 覆盖能力 |
|------|----------|----------|
| 招标文件解析 parse | test_01 ~ test_06 | 增、查、改、状态、列表、删 |
| 投标文件生成 generate | test_07 ~ test_13 | 增、查、改、状态、审核、列表、删 |
| 文件智能检查 check | test_14 ~ test_19 | 增、查、改、状态、列表、删 |
| 偏离表 deviation | test_20 ~ test_25 | 增、批量增、查、改、列表、删 |
| 合规审查 compliance | test_26 ~ test_31 | 增、批量增、查、改、列表、删 |
| 风险预警 risk | test_32 ~ test_38 | 增、查、改、处理、列表、条件查、删 |

## 五、实现要点

1. 遵循 `[资料]自动测试用例编写规范.md`：中文注释、→/← 请求响应打印、assert 逐字段回读比对。
2. 使用 `unique_suffix()` 生成唯一 projectId / fileName，避免重复运行数据冲突。
3. 新增后通过列表接口回读记录，对写入字段逐一 assert 验证。
4. 修复后端 `AiAssistantController` 列表接口 projectId 可选，与 API 文档一致；重建并重启服务后全部用例通过。

## 六、后端修复说明

- `generate/list`、`check/list`、`deviation/list`、`compliance/list`、`risk/list` 的 `projectId` 改为可选。
- `POST /parse` 新增成功后返回新建记录 ID（`data` 字段）。

## 七、已知限制

- 编排类接口（`/parse/{id}/execute`、`/generate/{id}/execute`、`/check/{id}/execute` 等依赖 AI 编排）未纳入本次 CRUD 自动化范围，可在后续迭代补充 Mock 或集成环境用例。
