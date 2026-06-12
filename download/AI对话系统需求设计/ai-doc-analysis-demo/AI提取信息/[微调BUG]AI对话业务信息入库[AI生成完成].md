# [微调BUG]AI对话业务信息入库[AI生成完成].md

## 1. 修改概述
修改"输出到数据库"流程：点击后由LLM分析对话内容，提取投标业务信息，按项目/包结构化入库。

## 2. 数据库变更

### 2.1 新增表

**bid_project（投标项目信息表）**：
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 项目ID |
| doc_id | BIGINT | 文档ID |
| project_name | VARCHAR(500) | 项目名称 |
| budget | VARCHAR(200) | 采购预算 |
| purchaser | VARCHAR(200) | 采购单位 |
| agent | VARCHAR(200) | 采购代理机构 |
| deadline | VARCHAR(200) | 磋商截止时间 |
| deposit | VARCHAR(500) | 磋商保证金 |
| qualification | TEXT | 供应商资格要求 |
| service_period | VARCHAR(500) | 服务期限 |
| eval_method | VARCHAR(200) | 评审办法 |
| ext_data | JSON | 扩展字段 |
| created_at | DATETIME | 创建时间 |

**bid_package（投标包信息表）**：
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 包ID |
| project_id | BIGINT | 项目ID |
| package_name | VARCHAR(200) | 包名称 |
| package_budget | VARCHAR(200) | 包预算金额 |
| service_content | TEXT | 服务内容摘要 |
| ext_data | JSON | 扩展字段 |
| created_at | DATETIME | 创建时间 |

**表关系**：bid_project 1:N bid_package（通过project_id关联）

## 3. 后端变更

### 3.1 新增文件
- `entity/BidProject.java` — 投标项目实体
- `entity/BidPackage.java` — 投标包实体
- `dao/BidProjectDao.java` — 投标项目DAO接口
- `dao/impl/BidProjectDaoImpl.java` — 投标项目DAO实现（insert/update/selectById/selectAll）
- `dao/BidPackageDao.java` — 投标包DAO接口
- `dao/impl/BidPackageDaoImpl.java` — 投标包DAO实现（insert/deleteByProjectId/selectByProjectId）
- `dto/ExtractBusinessRequest.java` — 业务提取请求DTO（docId + messages）
- `dto/ExtractBusinessResponse.java` — 业务提取响应DTO（projectId + packageCount）

### 3.2 修改文件
- `service/DatabaseService.java` — 新增extractAndSaveBusiness方法
- `service/impl/DatabaseServiceImpl.java` — 实现extractAndSaveBusiness：
  1. 查询bid_project全表获取已有项目列表
  2. 构建业务提取专用System Prompt（注入已有项目列表）
  3. 调用DeepSeek AI分析对话内容
  4. 解析AI返回的JSON，判断project_id > 0则更新，= 0则新增
  5. 入库bid_project + bid_package
- `controller/OutputController.java` — 新增POST /api/extract-business接口

### 3.3 去重逻辑
LLM智能匹配：后端查询全表项目列表注入System Prompt，LLM判断对话属于哪个已有项目，project_id > 0匹配更新，= 0新建。

## 4. 前端变更

### 4.1 修改文件
- `api/docApi.js` — 新增extractBusiness(docId, messages)方法
- `App.vue`：
  - handleOutputDb：改为直接打开弹窗（不再依赖analysisData）
  - handleConfirmDb：改为调用apiExtractBusiness，传docId和对话消息
- `components/DbModal.vue`：弹窗内容从keyInfo表格改为业务信息结构说明（bid_project + bid_package字段说明）

## 5. 接口示例

```
POST /api/extract-business
{"docId": 21, "messages": [{"role": "user", "content": "..."}, {"role": "assistant", "content": "..."}]}

响应：{"code": 200, "data": {"projectId": 1, "packageCount": 3}}
```

## 6. DDL文件
`download/AI提取信息/[TASK-001](详细设计)AI提取信息-DDL-bid.sql`
