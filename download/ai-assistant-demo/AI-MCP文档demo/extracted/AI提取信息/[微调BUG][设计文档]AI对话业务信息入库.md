# [微调BUG][设计文档]AI对话业务信息入库

## 1. 概述
- 文档目的：修改"输出到数据库"流程，点击后由LLM分析对话内容，提取投标业务信息，按包/金额/商务等结构化入库
- 系统范围：数据库入库模块 <span style="color:yellow">（修改）</span>、后端分析+入库接口 <span style="color:yellow">（修改）</span>、前端输出按钮逻辑 <span style="color:yellow">（修改）</span>
- 设计原则：最小化修改，复用现有架构，新增表存储结构化业务数据，扩展字段用JSON

## 2. 数据库设计

### 2.1 新增表 <span style="color:red">（新增）</span>

```sql
CREATE TABLE `bid_project` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `doc_id`        BIGINT       NOT NULL                COMMENT '文档ID',
  `project_name`  VARCHAR(500) DEFAULT NULL            COMMENT '项目名称',
  `budget`        VARCHAR(200) DEFAULT NULL            COMMENT '采购预算',
  `purchaser`     VARCHAR(200) DEFAULT NULL            COMMENT '采购单位',
  `agent`         VARCHAR(200) DEFAULT NULL            COMMENT '采购代理机构',
  `deadline`      VARCHAR(200) DEFAULT NULL            COMMENT '磋商截止时间',
  `deposit`       VARCHAR(500) DEFAULT NULL            COMMENT '磋商保证金',
  `qualification` TEXT         DEFAULT NULL            COMMENT '供应商资格要求',
  `service_period` VARCHAR(500) DEFAULT NULL           COMMENT '服务期限',
  `eval_method`   VARCHAR(200) DEFAULT NULL            COMMENT '评审办法',
  `ext_data`      JSON         DEFAULT NULL            COMMENT '扩展字段(放不下的信息)',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标项目信息表';

CREATE TABLE `bid_package` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '包ID',
  `project_id`      BIGINT       NOT NULL                COMMENT '项目ID',
  `package_name`    VARCHAR(200) NOT NULL                COMMENT '包名称(如:包一)',
  `package_budget`  VARCHAR(200) DEFAULT NULL            COMMENT '包预算金额',
  `service_content` TEXT         DEFAULT NULL            COMMENT '服务内容摘要',
  `ext_data`        JSON         DEFAULT NULL            COMMENT '扩展字段(商务/技术等详情)',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标包信息表';
```

**表关系**：bid_project 1:N bid_package（通过project_id关联）；bid_project通过doc_id关联doc_info

**数据流变化**：
```
原流程: 前端keyInfo → /api/output-db → doc_analysis_result(扁平category/content)
新流程: 前端点击"输出到数据库" → /api/extract-business → LLM分析对话 → 结构化JSON → bid_project + bid_package
```

## 3. 后端设计

### 3.1 业务信息提取与入库 <span style="color:yellow">（修改）</span>

**新增实体**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Entity | BidProject | server/entity/ |
| Entity | BidPackage | server/entity/ |
| Dao | BidProjectDao | server/dao/ |
| DaoImpl | BidProjectDaoImpl | server/dao/impl/ |
| Dao方法 | selectAll | 查询全表项目列表(id+project_name)，供LLM匹配 |
| Dao | BidPackageDao | server/dao/ |
| DaoImpl | BidPackageDaoImpl | server/dao/impl/ |
| DTO | ExtractBusinessRequest | server/dto/ |
| DTO | ExtractBusinessResponse | server/dto/ |

**修改类**：

| 类型 | 类名 | 修改内容 |
|------|------|----------|
| Controller | OutputController | 新增/api/extract-business接口 |
| Service | DatabaseService | 新增extractAndSaveBusiness方法 |
| ServiceImpl | DatabaseServiceImpl | 实现extractAndSaveBusiness |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/extract-business | LLM分析对话→提取业务信息→入库 |

**核心方法**：extractAndSaveBusiness

**去重逻辑**（LLM智能匹配，避免project_name字差导致重复）：
```
1. 后端先查询bid_project全表，获取已有项目列表 [{id, project_name}]
2. 将已有项目列表注入System Prompt，让LLM判断当前对话属于哪个已有项目
3. LLM返回结果中包含project_id字段：
   - project_id > 0 → 匹配到已有项目，更新该项目
   - project_id = 0 → 新项目，插入新记录
```

**业务流程**：
```
1. 接收docId和对话消息列表
2. 查询bid_project全表，获取已有项目列表 [{id, project_name}]
3. 构建业务提取专用System Prompt（注入已有项目列表），要求LLM输出结构化JSON:
   { "project": {project_id, ...基本信息}, "packages": [{包信息}] }
4. 调用DeepSeek AI分析
5. 解析AI返回的JSON
6. 判断project_id：
   > 0 → UPDATE bid_project + DELETE旧packages + 重新INSERT packages
   = 0 → INSERT新bid_project + INSERT packages
7. 返回入库结果（含projectId和packageCount）
```

**System Prompt关键指令**：
```
你是投标信息提取助手。从对话内容中提取以下结构化信息，以JSON格式返回。

【已有项目列表】
{existing_projects}

请先判断对话内容属于上述哪个已有项目（允许名称有少量字差），如果匹配则project_id填入对应id，否则project_id填0表示新项目。

输出格式：
- project: { project_id, project_name, budget, purchaser, agent, deadline, deposit, qualification, service_period, eval_method }
- packages: [{ package_name, package_budget, service_content, ext_data }]
ext_data用于存放无法归入固定字段的额外信息（如商务评分细则、技术要求等），以JSON对象形式存储。
仅输出JSON，不要输出其他内容。
```

**复用组件**：DeepSeek调用逻辑（复用ChatController中的httpx调用）、JdbcTemplate、雪花算法

## 4. 前端设计

### 4.1 App.vue <span style="color:yellow">（修改）</span>

**修改handleOutputDb方法**：
```
原: handleOutputDb → handlePreview → 弹窗确认 → /api/output-db（直接写keyInfo）
新: handleOutputDb → /api/extract-business（传docId+对话消息） → LLM分析后自动入库 → 提示结果
```

**修改handleConfirmDb方法**：
```
原: 调用apiOutputToDb写入doc_analysis_result
新: 调用apiExtractBusiness，传docId和当前对话消息，后端完成LLM分析+入库
```

### 4.2 docApi.js <span style="color:yellow">（修改）</span>

新增方法：
```javascript
export async function extractBusiness(docId, messages) {
  return request('/extract-business', {
    method: 'POST',
    body: { docId, messages }
  })
}
```

### 4.3 DbModal.vue <span style="color:yellow">（修改）</span>

弹窗内容从展示keyInfo表格改为展示即将提取的业务信息结构说明，确认后调extractBusiness

## 5. 接口示例

**业务信息提取入库**：
```
POST /api/extract-business
{"docId": 21, "messages": [{"role": "user", "content": "..."}, {"role": "assistant", "content": "..."}]}

响应：{"code": 200, "data": {"projectId": 1, "packageCount": 3}}
```

## 6. 开发任务

| 任务 | 优先级 |
|------|--------|
| 执行DDL（2张新表） | P0 |
| 创建BidProject/BidPackage实体和DAO | P0 |
| 修改OutputController新增/api/extract-business | P0 |
| 修改DatabaseService实现extractAndSaveBusiness | P0 |
| 修改前端App.vue输出按钮逻辑 | P0 |
| 修改docApi.js新增extractBusiness方法 | P0 |
| 修改DbModal.vue弹窗内容 | P1 |

---

## 7. BUG修改：首页增加项目列表展示

### 7.1 需求
在前端首页增加项目列表，展示bid_project和bid_package两张表的数据，让用户可查看已入库的投标项目及其包信息。

### 7.2 数据库
无变更，复用已有bid_project和bid_package表。

### 7.3 后端

**修改类**：

| 类型 | 类名 | 修改内容 |
|------|------|----------|
| Controller | OutputController | 新增GET /api/projects接口 |
| Service | DatabaseService | 新增getProjectList方法签名 |
| ServiceImpl | DatabaseServiceImpl | 实现getProjectList |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| GET | /api/projects?page={n}&size={n} | 分页查询项目及其包列表 |

**修改DAO方法**：BidProjectDao新增selectPage(int offset, int size)和countAll()方法，BidPackageDao复用selectByProjectId()。

**业务流程**：
```
1. 接收page(页码，从1开始)和size(每页条数，默认10)
2. 调用countAll()获取总条数，计算总页数
3. 调用selectPage(offset, size)获取当前页项目
4. 遍历当前页项目，调用selectByProjectId(projectId)获取其包列表
5. 组装返回 {total, page, size, projects: [{project + packages}]}
```

**接口示例**：
```
GET /api/projects?page=1&size=10

响应：{"code": 200, "data": {
  "total": 25, "page": 1, "size": 10,
  "projects": [
    {
      "id": 1, "projectName": "智慧园区", "budget": "500万",
      "purchaser": "XX局", "agent": "XX代理", "deadline": "2025-06-01",
      "deposit": "10万", "qualification": "...", "servicePeriod": "1年",
      "evalMethod": "综合评分法", "extData": {...}, "createdAt": "2025-05-01T10:00:00",
      "packages": [
        {"id":1, "packageName":"包一", "packageBudget":"200万", "serviceContent":"...", "extData":{...}}
      ]
    }
  ]
}}
```

### 7.4 前端

**新增组件**：

| 组件 | 路径 | 功能 |
|------|------|------|
| ProjectList.vue | front/src/components/ | 项目列表展示组件（含翻页） |
| Pagination.vue | front/src/components/ | 通用翻页组件 |

**修改文件**：

| 文件 | 修改内容 |
|------|----------|
| App.vue | 在上传区上方增加ProjectList组件，页面加载时调getProjects获取数据 |
| docApi.js | 新增getProjects()方法 |

**ProjectList.vue设计**：
- 顶部标题"📋 已入库项目列表"
- 每个项目一张卡片，展示：项目名称、采购预算、采购单位、截止时间
- 点击卡片展开/收起该项目的包列表（手风琴式）
- 包列表表格：包名称、包预算、服务内容摘要
- 底部集成Pagination.vue翻页组件
- 无数据时显示空状态提示

**Pagination.vue设计**：
- 显示：上一页/下一页按钮 + 当前页码/总页数 + 每页条数选择
- 上一页在第一页时禁用，下一页在最后一页时禁用
- 切换页码时emit('change', {page, size})事件，父组件重新请求数据

**数据流**：
```
页面加载 → GET /api/projects?page=1&size=10 → 渲染项目卡片列表+翻页
翻页操作 → GET /api/projects?page=n&size=10 → 重新渲染列表
点击卡片 → 展开/收起packages子列表（前端状态控制，无需额外请求）
```

### 7.5 开发任务

| 任务 | 优先级 |
|------|--------|
| BidProjectDao新增selectPage+countAll | P0 |
| OutputController新增GET /api/projects(分页) | P0 |
| DatabaseService新增getProjectList(分页) | P0 |
| 新增ProjectList.vue组件 | P0 |
| 新增Pagination.vue翻页组件 | P0 |
| App.vue集成ProjectList | P0 |
| docApi.js新增getProjects方法(含page/size参数) | P0 |
