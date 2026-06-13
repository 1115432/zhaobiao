# [TASK-001]AI智能助手（PC端）[接口测试][AI生成完成]

---

## 文档信息

| 项目 | 内容 |
|------|------|
| 所属平台 | AI智能招投标成本核控综合管理平台 |
| 所属模块 | AI智能助手（PC端） |
| 文档类型 | 接口测试完成文档 |
| 文档版本 | v1.0 |
| 创建日期 | 2026-06-05 |

---

## 一、测试概述

### 1.1 测试范围

对AI智能助手模块6大子模块的后端接口进行全面测试：

| 子模块 | 路由前缀 | 测试接口数 |
|--------|----------|-----------|
| 招标文件解析 | /ai-assistant/parse | 6 |
| 投标文件生成 | /ai-assistant/generate | 7 |
| 文件智能检查 | /ai-assistant/check | 6 |
| 偏离表 | /ai-assistant/deviation | 7 |
| 合规审查 | /ai-assistant/compliance | 7 |
| 风险预警 | /ai-assistant/risk | 7 |

### 1.2 测试框架

- **框架**：pytest + requests
- **认证**：Bearer Token（admin/admin123登录获取）
- **报告**：pytest-html生成HTML格式报告
- **基类**：BaseAPITest（封装GET/POST/PUT/DELETE请求方法）

### 1.3 测试结果

| 指标 | 数值 |
|------|------|
| 总用例数 | 40 |
| 通过数 | 40 |
| 失败数 | 0 |
| 通过率 | 100% |
| 执行耗时 | 3.68s |

---

## 二、测试用例清单

### 2.1 招标文件解析模块（6个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_01 | 新增解析结果 | POST /parse | code=200 + 字段assert比对 |
| test_02 | 查询解析结果详情 | GET /parse/{id} | 返回完整字段 |
| test_03 | 更新解析结果 | PUT /parse | 更新后字段assert比对 |
| test_04 | 更新解析状态 | PUT /parse/{id}/status | 状态变更验证 |
| test_05 | 按项目查询解析结果列表 | GET /parse/list | rows非空+total>=1 |
| test_06 | 删除解析结果 | DELETE /parse/{id} | 删除后查询为空 |

### 2.2 投标文件生成模块（7个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_07 | 新增生成任务 | POST /generate | code=200 + 字段assert比对 |
| test_08 | 查询生成任务详情 | GET /generate/{id} | 返回完整字段 |
| test_09 | 更新生成任务 | PUT /generate | 更新后字段assert比对 |
| test_10 | 更新生成状态 | PUT /generate/{id}/status | 状态变更验证 |
| test_11 | 审核生成任务 | PUT /generate/{id}/review | 审核状态变更验证 |
| test_12 | 按项目查询生成任务列表 | GET /generate/list | rows非空+total>=1 |
| test_13 | 删除生成任务 | DELETE /generate/{id} | 删除后查询为空 |

### 2.3 文件智能检查模块（6个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_14 | 新增检查报告 | POST /check | code=200 + 字段assert比对 |
| test_15 | 查询检查报告详情 | GET /check/{id} | 返回完整字段 |
| test_16 | 更新检查报告 | PUT /check | 更新后字段assert比对 |
| test_17 | 更新检查状态 | PUT /check/{id}/status | 状态变更验证 |
| test_18 | 按项目查询检查报告列表 | GET /check/list | rows非空+total>=1 |
| test_19 | 删除检查报告 | DELETE /check/{id} | 删除后查询为空 |

### 2.4 偏离表模块（7个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_20 | 新增偏离项 | POST /deviation | code=200 + 字段assert比对 |
| test_21 | 批量新增偏离项 | POST /deviation/batch | 列表记录数>=2 |
| test_22 | 查询偏离项详情 | GET /deviation/{id} | 返回完整字段 |
| test_23 | 更新偏离项 | PUT /deviation | 更新后字段assert比对 |
| test_24 | 按项目查询偏离项列表 | GET /deviation/list | rows非空+total>=1 |
| test_25 | 按偏离类型过滤查询 | GET /deviation/list?type=xxx | 过滤结果类型一致 |
| test_26 | 删除偏离项 | DELETE /deviation/{id} | 删除后查询为空 |

### 2.5 合规审查模块（7个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_27 | 新增合规审查项 | POST /compliance | code=200 + 字段assert比对 |
| test_28 | 批量新增合规审查项 | POST /compliance/batch | 列表记录数>=2 |
| test_29 | 查询合规审查项详情 | GET /compliance/{id} | 返回完整字段 |
| test_30 | 更新合规审查项 | PUT /compliance | 更新后字段assert比对 |
| test_31 | 按项目查询合规审查项列表 | GET /compliance/list | rows非空+total>=1 |
| test_32 | 按类别和状态过滤查询 | GET /compliance/list?category=xxx&status=xxx | 过滤结果一致 |
| test_33 | 删除合规审查项 | DELETE /compliance/{id} | 删除后查询为空 |

### 2.6 风险预警模块（7个用例）

| 用例编号 | 用例名称 | 测试方法 | 验证要点 |
|----------|----------|----------|----------|
| test_34 | 新增风险预警 | POST /risk | code=200 + 字段assert比对 |
| test_35 | 查询风险预警详情 | GET /risk/{id} | 返回完整字段 |
| test_36 | 更新风险预警 | PUT /risk | 更新后字段assert比对 |
| test_37 | 处理风险预警 | PUT /risk/{id}/handle | 处理状态变更验证 |
| test_38 | 按项目查询风险预警列表 | GET /risk/list | rows非空+total>=1 |
| test_39 | 按条件查询风险预警列表 | GET /risk/query?type=xxx&level=xxx&status=xxx | 过滤结果一致 |
| test_40 | 删除风险预警 | DELETE /risk/{id} | 删除后查询为空 |

---

## 三、代码修改记录

### 3.1 新增文件

| 文件 | 说明 |
|------|------|
| pytest/tests/api/test_ai_assistant.py | AI智能助手接口测试用例（40个） |
| ruoyi-common/.../SnowflakeIdUtils.java | 雪花算法ID生成工具类 |

### 3.2 修改文件

| 文件 | 修改内容 |
|------|----------|
| AiAssistantController.java | 所有insert操作前添加雪花ID生成逻辑 |

---

## 四、测试数据策略

- 使用时间戳后缀确保每次运行数据不重复
- 新增数据通过列表接口获取后逐字段assert比对
- 修改数据通过详情接口获取后逐字段assert比对
- 删除后验证详情接口返回空数据

---

*文档版本：v1.0 | 创建日期：2026-06-05*
