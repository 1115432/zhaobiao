# [详细设计]AI提取信息

## 1. 概述
- 文档目的：在现有 Spring Boot + DeepSeek AI 框架上，新增文档上传/解析/分析/入库完整业务链路，将前端从 Mock 模式改造为对接真实后端接口
- 系统范围：文件上传模块 <span style="color:red">（新增）</span>、文档解析模块 <span style="color:red">（新增）</span>、AI分析模块 <span style="color:red">（新增）</span>、对话模块 <span style="color:yellow">（修改）</span>、数据库入库模块 <span style="color:red">（新增）</span>、业务信息提取入库 <span style="color:red">（新增）</span>、项目列表查询 <span style="color:red">（新增）</span>、前端改造 <span style="color:yellow">（修改）</span>
- 设计原则：复用现有Spring Boot框架和DeepSeek调用逻辑、Apache POI解析文档、自增主键

## 2. 数据库设计

### 2.1 新增表 <span style="color:red">（新增）</span>

```sql
CREATE TABLE `doc_info` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '文档ID',
  `file_name`   VARCHAR(255) NOT NULL                COMMENT '文件名称',
  `file_size`   BIGINT       NOT NULL                COMMENT '文件大小(字节)',
  `content`     TEXT         NOT NULL                COMMENT '文档全文内容',
  `upload_path` VARCHAR(500) NOT NULL                COMMENT '上传存储路径',
  `page_count`  INT          DEFAULT 0               COMMENT '文档页数',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文档信息表';

CREATE TABLE `doc_analysis_result` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  `doc_id`      BIGINT       NOT NULL                COMMENT '文档ID',
  `category`    VARCHAR(100) NOT NULL                COMMENT '信息类别',
  `content`     TEXT         NOT NULL                COMMENT '提取内容',
  `confidence`  VARCHAR(10)  DEFAULT '中'            COMMENT '置信度(高/中/低)',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提取时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`),
  CONSTRAINT `fk_result_doc` FOREIGN KEY (`doc_id`) REFERENCES `doc_info`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分析结果表';

CREATE TABLE `chat_history` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `session_id`  VARCHAR(64)  NOT NULL                COMMENT '会话ID',
  `role`        VARCHAR(20)  NOT NULL                COMMENT '角色(user/assistant/system)',
  `content`     LONGTEXT     NOT NULL                COMMENT '消息内容',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息时间',
  PRIMARY KEY (`id`),
  INDEX `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='对话历史表';
```

### 2.2 后续新增表 <span style="color:yellow">（补充）</span>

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
  `ext_data`      JSON         DEFAULT NULL            COMMENT '扩展字段',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_doc_id` (`doc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标项目信息表';

CREATE TABLE `bid_package` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '包ID',
  `project_id`      BIGINT       NOT NULL                COMMENT '项目ID',
  `package_name`    VARCHAR(200) NOT NULL                COMMENT '包名称',
  `package_budget`  VARCHAR(200) DEFAULT NULL            COMMENT '包预算金额',
  `service_content` TEXT         DEFAULT NULL            COMMENT '服务内容摘要',
  `ext_data`        JSON         DEFAULT NULL            COMMENT '扩展字段',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标包信息表';
```

**表关系**：doc_info 1:N doc_analysis_result（外键级联删除）；chat_history通过session_id逻辑关联；bid_project 1:N bid_package（通过project_id）；bid_project N:1 doc_info（通过doc_id）

## 3. 后端设计

### 3.1 文件上传与解析 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Router | upload_router | demo/routers/ |
| Service | DocParser | demo/services/ |
| Service | DatabaseService | demo/services/ |
| Model | DocInfo | demo/models/ |
| Model | UploadResponse | demo/models/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/upload | 上传.docx文件并解析全文 |

**核心方法**：upload、parse、extract_text、save_doc_info

**业务流程**：
```
1. 校验文件格式为.docx
2. 生成文档ID（雪花算法），保存文件到uploads目录
3. 调用DocParser解析文档全文内容（python-docx）
4. 保存文档信息到doc_info表
5. 返回doc_id、file_name、file_size、content、page_count
```

**异常场景**：文件格式不合法、文件解析失败、文件过大

**复用组件**：FastAPI框架 **（引用）**

**新增理由**：现有 /api/chat 为纯对话接口，不涉及文件处理，无法复用

### 3.2 AI文档分析 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Router | analyze_router | demo/routers/ |
| Service | AnalysisService | demo/services/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/analyze | AI文档结构化分析 |

**核心方法**：analyze_document、build_system_prompt、parse_analysis_result

**业务流程**：
```
1. 构建文档分析专用System Prompt（角色=文档分析助手）
2. 注入输出格式要求（JSON: summary + key_info）
3. 注入文档全文内容
4. 调用DeepSeek AI（复用现有httpx调用逻辑）
5. 解析AI返回的结构化JSON
6. 返回摘要+关键信息列表
```

**异常场景**：AI调用失败、AI返回格式异常无法解析

**复用组件**：app.py中DeepSeek调用逻辑 **（引用）**

**相似类**：app.py的chat函数 **（引用）** — 同为调用DeepSeek，但chat为通用对话，AnalysisService为分析专用，需独立Prompt模板和JSON解析

### 3.3 多轮对话 <span style="color:yellow">（修改）</span>

**修改内容**：/api/chat接口增加doc_id可选参数，存在时自动注入文档内容作为System Prompt上下文

**修改原因**：追问需基于文档内容回答，需将文档上下文注入对话

**影响**：ChatRequest模型（增加doc_id字段）、chat函数（增加上下文注入逻辑）；doc_id可选，不传时行为与原接口一致

**业务流程**：
```
1. 接收messages列表和可选doc_id
2. 若doc_id存在，查询doc_info获取文档内容，构建上下文System Prompt插入messages头部
3. 调用DeepSeek AI对话（复用现有tool_call循环逻辑）
4. 返回AI回复
```

### 3.4 分析结果入库 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Router | output_router | demo/routers/ |
| Service | DatabaseService | demo/services/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/output-db | 分析结果写入数据库 |
| POST | /api/save-chat | 对话记录写入数据库 |

**核心方法**：save_analysis_results、save_chat_history、get_doc_content

**业务流程（output-db）**：
```
1. 校验doc_id对应文档存在
2. 批量插入分析结果到doc_analysis_result表
3. 返回写入条数
```

**业务流程（save-chat）**：
```
1. 生成会话ID（若未传入）
2. 批量插入对话记录到chat_history表
3. 返回写入条数
```

**异常场景**：文档不存在、数据库写入失败

**复用组件**：DatabaseService（同一服务类封装两个入库操作）

### 3.5 业务信息提取入库 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Entity | BidProject | server/entity/ |
| Entity | BidPackage | server/entity/ |
| Dao | BidProjectDao | server/dao/ |
| DaoImpl | BidProjectDaoImpl | server/dao/impl/ |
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

**去重逻辑**（LLM智能匹配）：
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
2. 查询bid_project全表，获取已有项目列表
3. 构建业务提取专用System Prompt（注入已有项目列表），要求LLM输出结构化JSON
4. 调用DeepSeek AI分析
5. 解析AI返回的JSON
6. 判断project_id：>0→UPDATE+DELETE旧packages+INSERT packages；=0→INSERT新project+packages
7. 返回入库结果（含projectId和packageCount）
```

**异常场景**：AI调用失败、AI返回JSON解析异常、数据库写入失败

**复用组件**：DeepSeek调用逻辑（复用ChatController中的httpx调用）、JdbcTemplate

### 3.6 项目列表查询 <span style="color:red">（新增）</span>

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

**修改DAO方法**：BidProjectDao新增selectPage(int offset, int size)和countAll()方法，BidPackageDao复用selectByProjectId()

**业务流程**：
```
1. 接收page(页码，从1开始)和size(每页条数，默认10)
2. 调用countAll()获取总条数，计算总页数
3. 调用selectPage(offset, size)获取当前页项目
4. 遍历当前页项目，调用selectByProjectId(projectId)获取其包列表
5. 组装返回 {total, page, size, totalPages, projects: [{project + packages}]}
```

## 4. 前端设计

### 4.1 页面
路径：`front/src/App.vue` <span style="color:yellow">（修改）</span>

**修改内容**：Mock数据流程替换为真实API调用流程

**影响分析**：
- handleFileUploaded：Mock定时器 → 调用api.uploadFile + api.analyzeDocument
- handleSend：Mock轮转回复 → 调用api.chat
- handleConfirmDb：Mock延时 → 调用api.outputToDb
- handleSaveChat：Mock延时 → 调用api.saveChat

**新增状态**：docId（当前文档ID）、docContent（文档全文）、sessionId（会话ID）

**新增逻辑**：handleConfirmDb改为调用apiExtractBusiness，传docId和当前对话消息
**新增组件**：ProjectList项目列表组件，入库成功后自动调用projectListRef.loadProjects()刷新

**移除**：MOCK_ANALYSIS引用、MOCK_REPLIES引用、replyIdx计数器

### 4.2 API文件 <span style="color:red">（新增）</span>

路径：`front/src/api/docApi.js`

```javascript
export const docApi = {
  upload: (formData) => request.post('/api/upload', formData),
  analyze: (data) => request.post('/api/analyze', data),
  chat: (data) => request.post('/api/chat', data),
  outputToDb: (data) => request.post('/api/output-db', data),
  saveChat: (data) => request.post('/api/save-chat', data),
  extractBusiness: (data) => request.post('/api/extract-business', data),
  getProjects: (page, size) => request.get('/api/projects', { params: { page, size } })
}
```

### 4.3 UploadSection.vue <span style="color:yellow">（修改）</span>

**修改内容**：processFile方法emit时携带File原始对象（而非仅name/size），供App.vue上传到后端

**影响**：仅修改emit参数，事件名不变，向后兼容

### 4.4 DbModal.vue <span style="color:yellow">（修改）</span>

**修改内容**：弹窗内容从展示keyInfo表格改为展示即将提取的业务信息结构说明，确认后调extractBusiness

### 4.5 新增组件 <span style="color:red">（新增）</span>

| 组件 | 路径 | 功能 |
|------|------|------|
| ProjectList.vue | front/src/components/ | 项目列表展示组件（含翻页） |
| Pagination.vue | front/src/components/ | 通用翻页组件 |

**ProjectList.vue设计**：
- 顶部标题"📋 已入库项目列表"
- 每个项目一张卡片：项目名称、采购预算、采购单位、截止时间
- 手风琴展开/收起：点击卡片展开详情（项目信息表格+包列表表格）
- 空状态提示
- 集成Pagination翻页组件
- 暴露loadProjects方法供外部刷新

**Pagination.vue设计**：
- 上一页/下一页按钮 + 当前页/总页数 + 每页条数选择（5/10/20/50）
- 边界禁用：第一页禁用上一页，最后一页禁用下一页
- emit('change', {page, size})事件

### 4.6 其他组件（无需修改）

| 组件 | 状态 | 说明 |
|------|------|------|
| ChatSection.vue **（引用）** | 不变 | 容器组件，仅传递props/emits |
| Composer.vue **（引用）** | 不变 | 输入框组件，纯UI交互 |
| ActionBar.vue **（引用）** | 不变 | 操作栏组件，纯UI展示 |
| MessageItem.vue **（引用）** | 不变 | 消息渲染组件 |
| MessageList.vue **（引用）** | 不变 | 消息列表组件 |
| ToastContainer.vue **（引用）** | 不变 | Toast容器组件 |

## 5. 接口示例

**文件上传**：
```
POST /api/upload
Content-Type: multipart/form-data
file: (binary .docx)

响应：{"doc_id": "308199388987478016", "file_name": "方案.docx", "file_size": 102400, "content": "文档全文...", "page_count": 42}
```

**AI分析**：
```
POST /api/analyze
{"doc_id": "308199388987478016", "content": "文档全文..."}

响应：{"summary": "文档摘要", "key_info": [{"id": 1, "category": "项目名称", "value": "智慧园区", "confidence": "高"}]}
```

**多轮对话**：
```
POST /api/chat
{"messages": [...], "doc_id": "308199388987478016", "api_key": "xxx", "model": "deepseek-chat"}

响应：{"api_delta": [...], "display_messages": [...], "done": true}
```

**分析结果入库**：
```
POST /api/output-db
{"doc_id": "308199388987478016", "results": [{"category": "项目名称", "content": "智慧园区", "confidence": "高"}]}

响应：{"count": 12}
```

**保存对话记录**：
```
POST /api/save-chat
{"session_id": "sess_001", "messages": [{"role": "user", "content": "..."}]}

响应：{"count": 5}
```

**业务信息提取入库**：
```
POST /api/extract-business
{"docId": 21, "messages": [{"role": "user", "content": "..."}, {"role": "assistant", "content": "..."}]}

响应：{"code": 200, "data": {"projectId": 1, "packageCount": 3}}
```

**项目列表查询**：
```
GET /api/projects?page=1&size=10

响应：{"code": 200, "data": {"total": 25, "page": 1, "size": 10, "totalPages": 3, "projects": [{"id": 1, "projectName": "智慧园区", "budget": "500万", "purchaser": "XX局", "agent": "XX代理", "deadline": "2025-06-01", "deposit": "10万", "qualification": "...", "servicePeriod": "1年", "evalMethod": "综合评分法", "extData": {...}, "createdAt": "2025-05-01T10:00:00", "packages": [{"id":1, "packageName":"包一", "packageBudget":"200万", "serviceContent":"...", "extData":{...}}]}]}}
```

## 6. 测试

### 6.1 自动化集成测试（Chrome DevTools）
路径：`tests/doc-analysis.spec.js`

**测试内容**：
- 文件上传：拖拽上传、点击上传、格式校验
- AI分析：分析结果展示、关键信息表格渲染
- 多轮对话：追问发送、AI回复展示
- 入库操作：预览弹窗、确认写入、Toast反馈

**执行**：通过测试用例管理系统执行

### 6.2 自动化接口测试（Pytest）
路径：`pytest/test_doc_analysis.py`

**测试内容**：
- /api/upload：文件上传成功、格式校验失败、大文件处理
- /api/analyze：分析成功、AI调用失败、JSON解析异常
- /api/chat：带文档上下文对话、不带上下文对话
- /api/output-db：入库成功、文档不存在
- /api/save-chat：保存成功、空消息处理

**执行**：`pytest pytest/test_doc_analysis.py`

### 6.3 人工业务测试
**测试内容**：
- 完整流程：上传→分析→追问→入库→保存
- 数据准确性：分析结果与文档内容一致性
- 用户体验：加载状态、错误提示、操作反馈

**测试工具**：手动操作前端页面

## 7. 开发任务

| 任务 | 优先级 |
|------|--------|
| 执行DDL（5张表） | P0 |
| 创建DocParser/AnalysisService/DatabaseService | P0 |
| 创建upload_router/analyze_router/output_router | P0 |
| 修改/api/chat增加doc_id上下文注入 | P0 |
| 创建BidProject/BidPackage实体和DAO | P0 |
| 修改OutputController新增/api/extract-business | P0 |
| 修改DatabaseService实现extractAndSaveBusiness | P0 |
| 修改OutputController新增GET /api/projects | P0 |
| 修改DatabaseService实现getProjectList | P0 |
| 创建前端docApi.js | P0 |
| 修改App.vue替换Mock为API调用+集成ProjectList | P0 |
| 修改DbModal.vue弹窗内容 | P1 |
| 新增ProjectList.vue组件 | P0 |
| 新增Pagination.vue翻页组件 | P0 |
| 修改UploadSection.vue传递File对象 | P1 |
| 接口测试 | P0 |
| 集成测试 | P1 |

## 8. 附录

**置信度枚举**：高、中、低

**会话ID规则**：sess_{timestamp}_{random}

**参考文档**：[需求文件]AI提取信息.md、[概要设计]AI提取信息.md、原型HTML
