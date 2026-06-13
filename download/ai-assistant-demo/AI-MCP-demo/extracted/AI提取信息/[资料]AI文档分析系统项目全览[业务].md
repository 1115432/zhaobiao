# [资料]AI文档分析系统项目全览[业务].md

## 1. 项目概述
AI文档分析系统，用户上传Word文档后由DeepSeek AI进行智能分析，支持多轮对话追问细节，可将投标业务信息结构化提取入库。

## 2. 技术栈
- **后端**：Spring Boot 3.2.5 + Java 17 + JdbcTemplate + MySQL + OkHttp + Apache POI + Lombok + Jackson
- **前端**：Vue 3.5 + Vite 8 + 纯CSS（无UI框架）
- **AI**：DeepSeek API（deepseek-chat模型）
- **数据库**：MySQL 8（ai-demo库）

## 3. 工程结构

### 3.1 后端（server/）
```
com.ai.parse/
├── Application.java          # 启动类
├── config/
│   └── GlobalExceptionHandler.java  # 全局异常处理
├── controller/
│   ├── UploadController.java   # POST /api/upload 文件上传
│   ├── AnalyzeController.java # POST /api/analyze AI文档分析
│   ├── ChatController.java    # POST /api/chat 多轮对话
│   └── OutputController.java  # POST /api/output-db 分析结果入库
│                              # POST /api/save-chat 对话记录保存
│                              # POST /api/extract-business 业务信息提取入库
├── dao/
│   ├── DocInfoDao.java / impl/DocInfoDaoImpl.java
│   ├── DocAnalysisResultDao.java / impl/DocAnalysisResultDaoImpl.java
│   ├── ChatHistoryDao.java / impl/ChatHistoryDaoImpl.java
│   ├── BidProjectDao.java / impl/BidProjectDaoImpl.java
│   └── BidPackageDao.java / impl/BidPackageDaoImpl.java
├── dto/
│   ├── ApiResponse.java          # 通用响应 {code, message, data}
│   ├── UploadResponse.java       # 上传响应
│   ├── AnalyzeRequest/Response   # 分析请求/响应
│   ├── ChatRequest/Response      # 对话请求/响应
│   ├── OutputDbRequest.java      # 分析结果入库请求
│   ├── SaveChatRequest.java      # 对话保存请求
│   ├── ExtractBusinessRequest.java  # 业务提取请求
│   └── ExtractBusinessResponse.java # 业务提取响应
├── entity/
│   ├── DocInfo.java           # 文档信息
│   ├── DocAnalysisResult.java # 分析结果
│   ├── ChatHistory.java       # 对话历史
│   ├── BidProject.java        # 投标项目
│   └── BidPackage.java        # 投标包
└── service/
    ├── DocParserService.java / impl/DocParserServiceImpl.java  # 文档解析
    ├── AnalysisService.java / impl/AnalysisServiceImpl.java     # AI分析
    ├── DeepSeekService.java / impl/DeepSeekServiceImpl.java     # DeepSeek调用
    └── DatabaseService.java / impl/DatabaseServiceImpl.java      # 数据库操作
```

### 3.2 前端（front/）
```
src/
├── App.vue              # 根组件，协调上传/对话/弹窗
├── main.js              # 入口
├── api/
│   └── docApi.js        # 后端API封装（upload/analyze/chat/outputToDb/saveChat/extractBusiness/getProjects）
├── components/
│   ├── UploadSection.vue  # 文件上传区
│   ├── ChatSection.vue    # 对话区容器
│   ├── MessageList.vue    # 消息列表
│   ├── MessageItem.vue    # 单条消息
│   ├── Composer.vue       # 输入框
│   ├── ActionBar.vue      # 操作栏（预览/输出/保存/清空）
│   ├── DbModal.vue        # 业务信息提取入库确认弹窗
│   ├── ProjectList.vue     # 项目列表展示（含翻页）
│   ├── Pagination.vue      # 通用翻页组件
│   └── ToastContainer.vue # Toast通知
├── composables/
│   └── useToast.js        # Toast组合函数
└── utils/
    └── helpers.js         # 工具函数（escapeHtml/now/confidenceTagClass）
```

## 4. 数据库设计（ai-demo库）

### 4.1 doc_info — 文档信息表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 文档ID |
| file_name | VARCHAR | 文件名称 |
| file_size | BIGINT | 文件大小 |
| content | TEXT | 文档全文 |
| upload_path | VARCHAR | 存储路径 |
| page_count | INT | 页数 |
| created_at | DATETIME | 上传时间 |

### 4.2 doc_analysis_result — 分析结果表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 结果ID |
| doc_id | BIGINT | 文档ID |
| category | VARCHAR | 信息类别 |
| content | VARCHAR | 提取内容 |
| confidence | VARCHAR | 置信度 |
| created_at | DATETIME | 提取时间 |

### 4.3 chat_history — 对话历史表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 记录ID |
| session_id | VARCHAR | 会话ID |
| role | VARCHAR | 角色 |
| content | TEXT | 消息内容 |
| created_at | DATETIME | 消息时间 |

### 4.4 bid_project — 投标项目信息表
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

### 4.5 bid_package — 投标包信息表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT | 包ID |
| project_id | BIGINT | 项目ID |
| package_name | VARCHAR(200) | 包名称 |
| package_budget | VARCHAR(200) | 包预算金额 |
| service_content | TEXT | 服务内容摘要 |
| ext_data | JSON | 扩展字段 |
| created_at | DATETIME | 创建时间 |

**表关系**：
- doc_info 1:N doc_analysis_result（通过doc_id）
- bid_project 1:N bid_package（通过project_id）
- bid_project N:1 doc_info（通过doc_id）

## 5. 接口清单

| 方法 | 路径 | 功能 | 请求体 | 响应data |
|------|------|------|--------|----------|
| POST | /api/upload | 上传文档 | FormData(file) | {docId,fileName,fileSize,content,pageCount} |
| POST | /api/analyze | AI分析 | {docId,content} | {summary,keyInfo:[{id,category,value,confidence}]} |
| POST | /api/chat | 多轮对话 | {messages,docId?} | {apiDelta,displayMessages,done} |
| POST | /api/output-db | 分析结果入库 | {docId,results} | {count} |
| POST | /api/save-chat | 保存对话 | {sessionId,messages} | {count} |
| POST | /api/extract-business | 业务信息提取入库 | {docId,messages} | {projectId,packageCount} |
| GET | /api/projects | 分页查询项目及包列表 | page,size(query) | {total,page,size,totalPages,projects:[{project+packages}]} |

## 6. 业务流程

### 6.1 文档分析流程
1. 用户上传Word文件 → 后端POI解析全文 → 存doc_info
2. 自动触发AI分析 → DeepSeek提取摘要+关键信息 → 返回前端展示
3. 用户可继续对话追问 → DeepSeek多轮对话（注入文档上下文）

### 6.2 业务信息提取入库流程
1. 用户点击"输出到数据库" → 弹窗展示bid_project/bid_package结构说明
2. 用户确认 → 前端调/api/extract-business，传docId+对话消息
3. 后端查询bid_project全表 → 构建System Prompt（注入已有项目列表）
4. DeepSeek分析对话 → 返回结构化JSON（project+packages）
5. 判断project_id：>0更新已有项目，=0新建项目
6. 入库bid_project + bid_package → 返回projectId和packageCount

### 6.3 去重逻辑
LLM智能匹配：将已有项目列表注入System Prompt，LLM判断对话属于哪个已有项目（允许名称有少量字差），project_id>0匹配更新，=0新建。

### 6.4 System Prompt设计原则（extract-business）
- 每个固定字段必须填写，原文未明确提及则填"未提及"，不得留空
- project.ext_data必须包含7个子对象：project_number/procurement_method/small_enterprise_policy/response_time/evaluation_details/contact_info/other
- package.service_content不少于50字，需含服务范围、服务对象、核心指标
- package.ext_data必须包含8个子对象：qualification_requirements/deposit/service_period/scoring_details/key_personnel/technical_requirements/response_requirement/other

### 6.5 项目列表展示流程
1. 页面加载 → GET /api/projects?page=1&size=10 → 渲染项目卡片列表+翻页
2. 翻页操作 → GET /api/projects?page=n&size=10 → 重新渲染列表
3. 点击卡片 → 展开/收起packages子列表（前端状态控制）
4. 入库成功 → 自动刷新项目列表

## 7. 配置要点
- 后端端口：8300
- 前端Vite代理：/api → http://localhost:8300
- 数据库：ai-demo（MySQL localhost:3306，root/123456）
- DeepSeek：base-url=https://api.deepseek.com，model=deepseek-chat
- 文件上传限制：50MB，仅支持.docx/.doc
- 上传目录：server/uploads/

## 8. 编码规范
- 后端：MVC分层（Controller→Service→Dao），JdbcTemplate操作数据库，雪花算法未使用（自增主键），Lombok@Data
- 前端：Vue3 Composition API（script setup），无状态管理库，CSS变量主题
- API统一响应：{code:200, message:"success", data:...}
- 全局异常处理：RuntimeException → ApiResponse.error(500, message)
- 传给LLM的消息中assistant内容需清理HTML标签（replace(/<[^>]*>/g,'')），避免浪费token和干扰提取精度
- 多步数据库操作（UPDATE+DELETE+INSERT）需加@Transactional事务保护，确保原子性
- 分页接口规范：page从1开始，size默认10，上限100；返回total/page/size/totalPages
- 前端翻页组件emit('change', {page, size})事件，父组件重新请求数据
