# [TASK-003] AI智能助手-子 - 接口测试任务

## 一、要做什么？

对 AI 智能助手模块后端接口进行自动化集成测试（Pytest），覆盖解析 CRUD + 编排、生成前置校验、检查六维结构、参标决策与项目状态同步。

**测试路径**：`pytest/test_ai_assistant.py`（新增）

## 二、有哪些测试模块？

| 模块 | 涉及接口 | 说明 |
|------|----------|------|
| 招标文件解析 | /parse CRUD、/parse/{id}/execute、/parse/{id}/decision | 解析全流程与决策 |
| 投标文件生成 | /generate CRUD、/generate/{id}/execute、/generate/recommend | 生成与前置校验 |
| 文件智能检查 | /check CRUD、/check/{id}/execute、/check/{id}/export、/check/{id}/submit-approval | 检查与审批 |
| 偏离/合规/风险 | 现有 CRUD 路径 | 明细维护 |

## 三、测试用例清单

### 3.1 parse CRUD + execute

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-PARSE-01 创建解析记录 | 验证 POST /parse 创建记录 | 返回解析 ID，parse_status 初始值正确 |
| TC-API-PARSE-02 触发 AI 解析 | 验证 POST /parse/{id}/execute | 状态流转 parsing → parsed；project_summary 等字段有值 |
| TC-API-PARSE-03 解析失败回写 | 验证 AI 异常场景 | parse_status 回写 failed |
| TC-API-PARSE-04 防重复解析 | 验证 parsing 状态下再次 execute | 拒绝重复触发 |
| TC-API-PARSE-05 解析列表与详情 | 验证 GET /parse/list、GET /parse/{id} | 列表分页与详情字段完整 |

### 3.2 generate 前置校验

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-GEN-01 无 parse_result_id 创建生成 | 验证生成前置校验 | 无关联解析时返回 400 |
| TC-API-GEN-02 未 parsed 状态触发 generate | 验证 parse_status 校验 | 非 parsed 状态返回错误 |
| TC-API-GEN-03 正常触发生成 | 验证 POST /generate/{id}/execute | generate_status 流转 generating → completed |
| TC-API-GEN-04 模板推荐 | 验证 GET /generate/recommend | 返回与解析结果匹配的模板列表 |
| TC-API-GEN-05 偏离表导出 | 验证 GET /generate/{id}/deviation/export | 返回 Excel/Word 文件流 |
| TC-API-GEN-06 版本留存 | 验证生成完成后 | bid_doc_version 新增记录，version_no 递增 |

### 3.3 check execute

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-CHK-01 无解析基准触发检查 | 验证检查前置校验 | 无 parse_result 时阻断 |
| TC-API-CHK-02 触发 AI 检查 | 验证 POST /check/{id}/execute | check_status 流转 checking → completed |
| TC-API-CHK-03 check_detail 六维结构 | 验证检查完成后 JSON 结构 | dimensions 含 complete/consist/error/comply/sensitive/coverage |
| TC-API-CHK-04 评分与 issue 计数 | 验证统计字段 | total_score、high/medium/low_issue_count 与 check_detail 一致 |
| TC-API-CHK-05 检查报告导出 | 验证 GET /check/{id}/export | 返回 PDF/Word 报告 |
| TC-API-CHK-06 提交审批 | 验证 POST /check/{id}/submit-approval | 返回 flowId，协同审批模块可查询 |

### 3.4 decision 参标决策

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-DEC-01 决定参标 | 验证 PUT /parse/{id}/decision decision=bid | bid_decision=bid，项目状态为投标准备中 |
| TC-API-DEC-02 放弃参标 | 验证 PUT /parse/{id}/decision decision=abandon | bid_decision=abandon，abandon_reason 写入，项目归档 |
| TC-API-DEC-03 风险/合规批量写入 | 验证解析完成后 | bid_risk_alert、bid_compliance_item 含 parse_result_id |

### 3.5 风险/合规/偏离 CRUD

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-DTL-01 风险预警 CRUD | 验证现有风险接口 | 列表、handle 状态更新 |
| TC-API-DTL-02 偏离表明细 | 验证偏离 CRUD | 与 generate_task 关联 |
| TC-API-DTL-03 合规项明细 | 验证合规 CRUD | parse_result_id / check_report_id 场景区分 |

## 四、测试数据准备

| 数据 | 说明 |
|------|------|
| 测试项目 | 含 project_id，已挂载知识库 |
| 招标文件 | 可上传的 PDF/Word 测试文件 |
| 解析记录 | parse_status=parsed 的基准记录 |
| 生成任务 | 含 parse_result_id 的生成任务 |
| 检查报告 | 含 parse_result_id、generate_task_id 的检查记录 |
