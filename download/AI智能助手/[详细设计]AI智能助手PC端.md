# [详细设计]AI智能助手（PC端）

## 1. 概述

- **文档目的**：在现有RuoYi（Spring Boot + Vue3）框架上，新增AI智能助手完整业务链路，包含招标文件解析、投标文件生成、投标文件检查三大核心模块，复用AI对话系统的对话/MCP/Skill/Rule能力
- **系统范围**：
  - 招标文件解析模块 <span style="color:red">（新增）</span>：文件上传、AI结构化解析、解析结果管理、风险识别、解析报告
  - 投标文件生成模块 <span style="color:red">（新增）</span>：模板匹配、AI内容生成、偏离表生成、企业信息匹配、生成任务管理
  - 投标文件检查模块 <span style="color:red">（新增）</span>：完整性检查、一致性检查、合规审查、常见错误检测、评分点覆盖分析、检查报告
  - AI对话模块 <span style="color:yellow">（引用）</span>：复用ai_chat_session/ai_chat_message/ai_model_config，新增业务上下文注入
  - 前端页面 <span style="color:yellow">（修改）</span>：现有6个静态页面改造为对接真实后端接口
- **设计原则**：
  - 复用RuoYi框架的Controller-Service-Mapper三层架构、通用返回体AjaxResult、分页组件TableDataInfo
  - 复用AI对话系统的AiModelService（上下文组装+流式调用+工具调用）、SSE输出、Skill/Rule管理
  - 复用现有bid_project/bid_template/bid_knowledge_item/bid_collab_document/bid_doc_version/bid_approval_flow业务接口
  - 所有新增表遵循RuoYi基础字段规范（is_valid、create_user、create_time、update_user、update_time、tenant_id）
  - 数据库操作复用MyBatis，逻辑删除复用is_valid字段
- **参考文档**：[概要设计]AI智能助手（PC端）、[详细设计]AI对话系统、[售前需求]AI智能标书、[售前需求]招标文件智能解析、[售前需求]投标文件智能生成、[售前需求]投标文件智能检查、RuoYi业务模块开发规范、AI提取信息Demo详细设计

## 2. 数据库设计

### 2.1 新增表 <span style="color:red">（新增）</span>

```sql
-- 招标文件解析结果表
CREATE TABLE `bid_doc_parse_result` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id`        BIGINT       NOT NULL                COMMENT '关联项目ID',
  `file_name`         VARCHAR(255) NOT NULL                COMMENT '招标文件名称',
  `file_url`          VARCHAR(500) NOT NULL                COMMENT '文件存储路径',
  `file_size`         BIGINT       DEFAULT 0               COMMENT '文件大小(字节)',
  `status`            TINYINT      DEFAULT 0               COMMENT '解析状态(0待解析 1解析中 2已完成 3失败)',
  `project_name`      VARCHAR(200) DEFAULT NULL            COMMENT '项目名称',
  `bid_no`            VARCHAR(50)  DEFAULT NULL            COMMENT '招标编号',
  `budget`            VARCHAR(100) DEFAULT NULL            COMMENT '预算金额',
  `deadline`          DATETIME     DEFAULT NULL            COMMENT '投标截止时间',
  `service_period`    VARCHAR(200) DEFAULT NULL            COMMENT '服务期限',
  `eval_method`       VARCHAR(100) DEFAULT NULL            COMMENT '评审办法',
  `qualification`     TEXT         DEFAULT NULL            COMMENT '供应商资格要求',
  `deposit`           VARCHAR(200) DEFAULT NULL            COMMENT '投标保证金',
  `purchaser`         VARCHAR(200) DEFAULT NULL            COMMENT '采购单位',
  `agent`             VARCHAR(200) DEFAULT NULL            COMMENT '采购代理机构',
  `risk_summary`      TEXT         DEFAULT NULL            COMMENT '风险摘要JSON',
  `score_summary`     TEXT         DEFAULT NULL            COMMENT '评分标准摘要JSON',
  `parse_time`        DATETIME     DEFAULT NULL            COMMENT '解析完成时间',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='招标文件解析结果表';

-- 招标文件解析条目表
CREATE TABLE `bid_doc_parse_item` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `result_id`         BIGINT       NOT NULL                COMMENT '关联解析结果ID',
  `category`          VARCHAR(50)  NOT NULL                COMMENT '信息类别(qualification/requirement/scoring/rejection/document/contract/payment)',
  `title`             VARCHAR(200) NOT NULL                COMMENT '条目标题',
  `content`           TEXT         NOT NULL                COMMENT '提取内容',
  `source_ref`        VARCHAR(100) DEFAULT NULL            COMMENT '原文引用位置(如§3.2.4)',
  `confidence`        VARCHAR(10)  DEFAULT '中'            COMMENT '置信度(高/中/低)',
  `risk_level`        VARCHAR(10)  DEFAULT NULL            COMMENT '风险等级(high/med/low，仅风险条目)',
  `sort_order`        INT          DEFAULT 0               COMMENT '排序号',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_result_id` (`result_id`),
  INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='招标文件解析条目表';

-- 投标文件检查报告表
CREATE TABLE `bid_doc_check_report` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id`        BIGINT       NOT NULL                COMMENT '关联项目ID',
  `doc_name`          VARCHAR(128) NOT NULL                COMMENT '关联文档标识',
  `total_score`       INT          DEFAULT 0               COMMENT '总评分(0-100)',
  `error_count`       INT          DEFAULT 0               COMMENT '严重问题数',
  `warn_count`        INT          DEFAULT 0               COMMENT '警告问题数',
  `ok_count`          INT          DEFAULT 0               COMMENT '通过项数',
  `status`            TINYINT      DEFAULT 0               COMMENT '检查状态(0待检查 1检查中 2已完成 3失败)',
  `check_time`        DATETIME     DEFAULT NULL            COMMENT '检查完成时间',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_doc_name` (`doc_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标文件检查报告表';

-- 投标文件检查条目表
CREATE TABLE `bid_doc_check_item` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `report_id`         BIGINT       NOT NULL                COMMENT '关联检查报告ID',
  `dimension`         VARCHAR(50)  NOT NULL                COMMENT '检查维度(complete/consist/error/comply/sensitive/score)',
  `severity`          VARCHAR(10)  NOT NULL                COMMENT '严重程度(high/med/low)',
  `title`             VARCHAR(200) NOT NULL                COMMENT '问题描述',
  `detail`            TEXT         DEFAULT NULL            COMMENT '问题详情',
  `fix_suggestion`    TEXT         DEFAULT NULL            COMMENT '修复建议',
  `source_ref`        VARCHAR(100) DEFAULT NULL            COMMENT '原文引用位置',
  `is_fixed`          TINYINT      DEFAULT 0               COMMENT '是否已修复(0未修复 1已修复)',
  `sort_order`        INT          DEFAULT 0               COMMENT '排序号',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_report_id` (`report_id`),
  INDEX `idx_dimension` (`dimension`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标文件检查条目表';

-- 投标文件生成任务表
CREATE TABLE `bid_doc_generate_task` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id`        BIGINT       NOT NULL                COMMENT '关联项目ID',
  `template_id`       BIGINT       DEFAULT NULL            COMMENT '关联模板ID',
  `parse_result_id`   BIGINT       DEFAULT NULL            COMMENT '关联解析结果ID',
  `task_name`         VARCHAR(200) NOT NULL                COMMENT '任务名称',
  `status`            TINYINT      DEFAULT 0               COMMENT '任务状态(0待生成 1生成中 2已完成 3失败)',
  `progress`          INT          DEFAULT 0               COMMENT '完成进度(0-100)',
  `doc_name`          VARCHAR(128) DEFAULT NULL            COMMENT '生成文档标识',
  `generate_time`     DATETIME     DEFAULT NULL            COMMENT '生成完成时间',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_project_id` (`project_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标文件生成任务表';

-- 投标文件生成章节表
CREATE TABLE `bid_doc_generate_section` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id`           BIGINT       NOT NULL                COMMENT '关联生成任务ID',
  `section_key`       VARCHAR(50)  NOT NULL                COMMENT '章节标识(cover/letter/biz/deviation/cert/perf/team/tech/plan/quality/safety/bim/price)',
  `section_title`     VARCHAR(200) NOT NULL                COMMENT '章节标题',
  `chapter`           VARCHAR(20)  DEFAULT NULL            COMMENT '所属章节编号',
  `ai_generated`      TINYINT      DEFAULT 1               COMMENT '是否AI生成(1是 0否)',
  `status`            TINYINT      DEFAULT 0               COMMENT '生成状态(0待生成 1生成中 2已完成 3跳过)',
  `content`           LONGTEXT     DEFAULT NULL            COMMENT '生成内容',
  `sort_order`        INT          DEFAULT 0               COMMENT '排序号',
  `is_valid`          TINYINT      DEFAULT 1               COMMENT '是否有效(1有效 0无效)',
  `create_user`       BIGINT       DEFAULT NULL            COMMENT '创建人',
  `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       BIGINT       DEFAULT NULL            COMMENT '更新人',
  `update_time`       DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         BIGINT       DEFAULT NULL            COMMENT '租户ID',
  PRIMARY KEY (`id`),
  INDEX `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投标文件生成章节表';
```

**表关系**：
- bid_doc_parse_result 1:N bid_doc_parse_item（通过result_id）
- bid_doc_parse_result N:1 bid_project（通过project_id）
- bid_doc_check_report 1:N bid_doc_check_item（通过report_id）
- bid_doc_check_report N:1 bid_project（通过project_id）
- bid_doc_generate_task 1:N bid_doc_generate_section（通过task_id）
- bid_doc_generate_task N:1 bid_project（通过project_id）
- bid_doc_generate_task N:1 bid_template（通过template_id）
- bid_doc_generate_task N:1 bid_doc_parse_result（通过parse_result_id）

### 2.2 复用表 <span style="color:yellow">（引用）</span>

| 表名 | 说明 | 复用方式 |
|------|------|----------|
| bid_project | 招投标项目表 | 解析/生成/检查均关联项目ID |
| bid_template | 模板库表 | 生成时选择模板 |
| bid_knowledge_item | 知识条目表 | 生成时匹配企业资质/业绩 |
| bid_collab_document | 协同文档表 | 生成完成后创建协同文档 |
| bid_doc_version | 文档版本表 | 生成/检查后创建版本记录 |
| bid_approval_flow | 审批流程表 | 检查通过后发起审批 |
| ai_chat_session | AI对话会话表 | 解析/生成/检查均通过对话交互 |
| ai_chat_message | AI对话消息表 | 记录AI交互过程 |
| ai_model_config | AI模型配置表 | 获取模型连接信息 |
| ai_skill | AI技能表 | 配置解析/生成/检查技能 |
| ai_rule | AI规则表 | 配置业务约束规则 |

## 3. 后端设计

### 3.1 招标文件解析 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Domain | BidDocParseResult | domain/ |
| Domain | BidDocParseItem | domain/ |
| Mapper | BidDocParseResultMapper | mapper/ |
| Mapper | BidDocParseItemMapper | mapper/ |
| Service | IBidDocParseService | service/ |
| ServiceImpl | BidDocParseServiceImpl | service/impl/ |
| Controller | BidDocParseController | controller/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/ai-assistant/parse/upload | 上传招标文件并创建解析任务 |
| GET | /api/ai-assistant/parse/list | 查询解析结果列表（分页） |
| GET | /api/ai-assistant/parse/{id} | 获取解析结果详情（含条目列表） |
| POST | /api/ai-assistant/parse/{id}/reparse | 重新解析 |
| DELETE | /api/ai-assistant/parse/{id} | 删除解析结果 |

**核心方法**：uploadAndParse、doParse、buildParsePrompt、parseAiResult、saveParseResult

**业务流程**：
```
1. 校验文件格式（docx/pdf）和大小（≤50MB）
2. 保存文件到MinIO，创建bid_doc_parse_result记录（status=0）
3. 更新status=1（解析中）
4. 读取文件全文内容（Apache POI / Apache PDFBox）
5. 构建解析专用System Prompt（角色=招标文件分析助手，输出JSON格式）
6. 注入Skill和Rule约束（参考AI对话系统AiModelService逻辑）
7. 调用DeepSeek AI（复用AiModelService的流式调用+工具调用循环）
8. 解析AI返回的结构化JSON（项目信息+资格要求+评分标准+废标条款+风险项）
9. 更新bid_doc_parse_result主表字段（project_name/bid_no/budget等）
10. 批量插入bid_doc_parse_item条目
11. 更新status=2（已完成），记录parse_time
12. 返回解析结果
```

**异常场景**：文件格式不合法、文件解析失败、AI调用失败、AI返回JSON解析异常

**复用组件**：AiModelService **（引用）** — 复用上下文组装+流式调用+工具调用循环；CommonFileController **（引用）** — 复用文件上传

**相似类**：AI提取信息Demo的AnalysisService **（参考）** — 同为文档上传→AI解析→结构化提取，但本模块基于RuoYi框架实现

### 3.2 投标文件生成 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Domain | BidDocGenerateTask | domain/ |
| Domain | BidDocGenerateSection | domain/ |
| Mapper | BidDocGenerateTaskMapper | mapper/ |
| Mapper | BidDocGenerateSectionMapper | mapper/ |
| Service | IBidDocGenerateService | service/ |
| ServiceImpl | BidDocGenerateServiceImpl | service/impl/ |
| Controller | BidDocGenerateController | controller/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/ai-assistant/generate/start | 启动生成任务（选择模板+解析结果） |
| GET | /api/ai-assistant/generate/list | 查询生成任务列表（分页） |
| GET | /api/ai-assistant/generate/{id} | 获取生成任务详情（含章节列表） |
| POST | /api/ai-assistant/generate/{id}/section/{sectionId}/regenerate | 重新生成单个章节 |
| POST | /api/ai-assistant/generate/{id}/export | 导出生成文档 |

**核心方法**：startGenerate、generateSection、buildGeneratePrompt、matchTemplate、createCollabDocument

**业务流程**：
```
1. 校验项目存在且有关联的解析结果
2. 模板匹配：根据解析结果的行业/项目类型，从bid_template匹配推荐模板（按匹配度排序）
3. 创建bid_doc_generate_task记录（status=0）
4. 初始化章节列表（从模板结构解析，插入bid_doc_generate_section）
5. 更新status=1（生成中）
6. 逐章节生成：
   a. 非AI章节（cover等）→ 直接从模板复制
   b. AI章节 → 构建生成Prompt（注入解析结果+企业信息+知识库匹配内容）
   c. 调用DeepSeek AI生成章节内容
   d. 保存到bid_doc_generate_section.content，更新status=2
7. 全部章节完成后：
   a. 更新task.status=2，记录generate_time
   b. 调用ICollabEditService.createDocument创建协同文档
   c. 调用ICollabEditService.saveDocument保存初始版本
8. 返回生成结果
```

**偏离表生成**：
```
1. 从解析结果提取资格要求和响应要求条目（category=qualification/requirement）
2. 从知识库匹配企业资质信息（调用IKnowledgeService.searchKnowledge）
3. 构建偏离表生成Prompt（要求逐条对比：要求→响应→偏离状态）
4. AI生成偏离表JSON
5. 作为特殊章节（sectionKey=deviation）保存
```

**异常场景**：项目不存在、解析结果不存在、模板不存在、AI调用失败、章节生成部分失败

**复用组件**：AiModelService **（引用）**；ITemplateService **（引用）** — 模板查询和匹配；IKnowledgeService **（引用）** — 企业资质/业绩检索；ICollabEditService **（引用）** — 创建协同文档

### 3.3 投标文件检查 <span style="color:red">（新增）</span>

**类清单**：

| 类型 | 类名 | 路径 |
|------|------|------|
| Domain | BidDocCheckReport | domain/ |
| Domain | BidDocCheckItem | domain/ |
| Mapper | BidDocCheckReportMapper | mapper/ |
| Mapper | BidDocCheckItemMapper | mapper/ |
| Service | IBidDocCheckService | service/ |
| ServiceImpl | BidDocCheckServiceImpl | service/impl/ |
| Controller | BidDocCheckController | controller/ |

**接口定义**：

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /api/ai-assistant/check/start | 启动检查任务 |
| GET | /api/ai-assistant/check/list | 查询检查报告列表（分页） |
| GET | /api/ai-assistant/check/{id} | 获取检查报告详情（含问题条目） |
| PUT | /api/ai-assistant/check/item/{id}/fix | 标记问题已修复 |
| GET | /api/ai-assistant/check/{id}/history | 获取历史检查版本对比 |

**核心方法**：startCheck、doCheck、buildCheckPrompt、checkDimension、generateReport

**业务流程**：
```
1. 校验项目存在且有关联文档（bid_collab_document）
2. 获取文档最新版本内容（调用BidDocVersionMapper查询）
3. 获取关联的解析结果（作为检查基准）
4. 创建bid_doc_check_report记录（status=0）
5. 更新status=1（检查中）
6. 逐维度检查（6个维度）：
   a. 完整性检查(complete)：对照解析结果的要求条目，检查投标文件是否包含所有必需章节
   b. 一致性检查(consist)：检查报价、工期、项目编号等关键数据是否前后一致
   c. 常见错误检测(error)：检查格式、编号、签字页等常见问题
   d. 合规性审查(comply)：对照废标条款和资格要求，检查是否满足
   e. 敏感信息检查(sensitive)：检查是否泄露企业敏感信息
   f. 评分点覆盖分析(score)：对照评分标准，分析各评分项覆盖情况
7. 每个维度构建检查Prompt，调用AI分析，解析返回的问题列表
8. 批量插入bid_doc_check_item条目
9. 计算总评分和各维度评分
10. 更新report.status=2，记录check_time
11. 返回检查报告
```

**异常场景**：项目不存在、文档不存在、无解析结果、AI调用失败

**复用组件**：AiModelService **（引用）**；BidDocVersionMapper **（引用）** — 获取文档版本内容；IApprovalFlowService **（引用）** — 检查通过后可发起审批

### 3.4 AI对话上下文注入 <span style="color:yellow">（修改）</span>

**修改类**：

| 类型 | 类名 | 修改内容 |
|------|------|----------|
| Service | AiModelService | 新增businessContext参数，支持注入解析结果/生成任务/检查报告上下文 |
| Controller | ChatController | /api/chat/send新增businessType和businessId参数 |

**修改原因**：AI智能助手各模块的对话需注入业务上下文（如解析结果、生成章节），使AI回答基于具体业务数据

**业务流程**：
```
1. 接收sessionId、content、businessType(parse/generate/check)、businessId
2. 若businessType存在，查询对应业务数据构建上下文System Prompt
3. 注入Skill和Rule约束（复用现有逻辑）
4. 调用AI对话（复用现有流式+工具调用循环）
5. 返回SSE流
```

## 4. 前端设计

### 4.1 招标文件解析页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/parse/index.vue`

**修改内容**：Mock数据流程替换为真实API调用流程

**组件清单**：

| 组件 | 路径 | 功能 | 状态 |
|------|------|------|------|
| ParseView | views/ai-assistant/parse/index.vue | 解析主页面 | <span style="color:yellow">（修改）</span> |
| FileUploadSection | components/parse/FileUploadSection.vue | 文件上传区域 | <span style="color:red">（新增）</span> |
| ParseResultPanel | components/parse/ParseResultPanel.vue | 解析结果展示面板 | <span style="color:red">（新增）</span> |
| RiskItemCard | components/parse/RiskItemCard.vue | 风险条目卡片 | <span style="color:red">（新增）</span> |
| ScoreItemBar | components/parse/ScoreItemBar.vue | 评分项进度条 | <span style="color:red">（新增）</span> |
| PageHeader **（引用）** | components/ai-assistant/ | 页面标题栏 | **（引用）** |
| StatCard **（引用）** | components/ai-assistant/ | 统计卡片 | **（引用）** |
| StepBar **（引用）** | components/ai-assistant/ | 步骤条 | **（引用）** |
| FileStatusTag **（引用）** | components/ai-assistant/ | 文件状态标签 | **（引用）** |
| RiskLevelTag **（引用）** | components/ai-assistant/ | 风险等级标签 | **（引用）** |

**核心交互流程**：

**上传文件并解析**：
```
1. 拖拽或点击上传招标文件（.docx/.pdf）
2. 调用POST /api/ai-assistant/parse/upload
3. 展示解析进度（StepBar：上传→解析中→完成）
4. 解析完成后自动刷新结果列表
```

**查看解析结果**：
```
1. 点击解析记录行
2. 调用GET /api/ai-assistant/parse/{id}
3. 展示结构化信息：项目信息+资格要求+评分标准+风险项+废标条款
4. 风险项按等级高→中→低排序，RiskLevelTag标识
5. 评分项展示覆盖状态和分数占比，ScoreItemBar可视化
```

### 4.2 投标文件生成页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/generate/index.vue`

**修改内容**：Mock数据流程替换为真实API调用流程

**组件清单**：

| 组件 | 路径 | 功能 | 状态 |
|------|------|------|------|
| GenerateView | views/ai-assistant/generate/index.vue | 生成主页面 | <span style="color:yellow">（修改）</span> |
| TemplateSelectModal | components/generate/TemplateSelectModal.vue | 模板选择弹窗 | <span style="color:red">（新增）</span> |
| SectionList | components/generate/SectionList.vue | 章节列表 | <span style="color:red">（新增）</span> |
| SectionEditor | components/generate/SectionEditor.vue | 章节内容编辑器 | <span style="color:red">（新增）</span> |
| DeviationTag **（引用）** | components/ai-assistant/ | 偏离状态标签 | **（引用）** |
| SectionBlock **（引用）** | components/ai-assistant/ | 章节块 | **（引用）** |

**核心交互流程**：

**启动生成**：
```
1. 选择项目（从bid_project列表）
2. 选择关联的解析结果（从已解析的招标文件）
3. 弹窗选择模板（TemplateSelectModal，按匹配度排序）
4. 调用POST /api/ai-assistant/generate/start
5. 展示生成进度（逐章节状态更新）
```

**查看/编辑章节**：
```
1. 章节列表展示各章节生成状态（待生成/生成中/已完成/跳过）
2. 点击章节查看AI生成内容
3. 可手动编辑修改内容
4. 可点击"重新生成"调用regenerate接口
5. 全部完成后可"导出文档"
```

### 4.3 投标文件检查页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/check/index.vue`

**修改内容**：Mock数据流程替换为真实API调用流程

**组件清单**：

| 组件 | 路径 | 功能 | 状态 |
|------|------|------|------|
| CheckView | views/ai-assistant/check/index.vue | 检查主页面 | <span style="color:yellow">（修改）</span> |
| DimensionCard | components/check/DimensionCard.vue | 检查维度卡片 | <span style="color:red">（新增）</span> |
| IssueList | components/check/IssueList.vue | 问题列表 | <span style="color:red">（新增）</span> |
| IssueDetail | components/check/IssueDetail.vue | 问题详情弹窗 | <span style="color:red">（新增）</span> |
| ScoreBar **（引用）** | components/ai-assistant/ | 评分进度条 | **（引用）** |
| SeverityTag **（引用）** | components/ai-assistant/ | 严重程度标签 | **（引用）** |

**核心交互流程**：

**启动检查**：
```
1. 选择项目和文档
2. 调用POST /api/ai-assistant/check/start
3. 展示检查进度（6维度逐个完成）
4. 完成后展示检查报告
```

**查看检查结果**：
```
1. 顶部统计卡片：总评分/严重问题/警告/通过
2. 维度卡片网格：6个维度各显示评分和问题数
3. 问题列表：按严重程度排序，SeverityTag标识
4. 点击问题查看详情和修复建议
5. 可标记"已修复"
6. 历史版本对比（折线图：评分趋势）
```

### 4.4 偏离表页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/deviation/index.vue`

**修改内容**：从Mock改为调用生成模块的偏离表数据

**核心交互**：
```
1. 选择项目
2. 调用GET /api/ai-assistant/generate/{taskId}获取偏离表章节
3. 表格展示：招标要求→我方响应→偏离状态
4. DeviationTag标识偏离类型（完全响应/正偏离/负偏离/未响应）
```

### 4.5 风险预警页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/risk/index.vue`

**修改内容**：从Mock改为调用解析模块的风险条目数据

**核心交互**：
```
1. 调用GET /api/ai-assistant/parse/list获取所有解析结果
2. 聚合所有解析结果中的风险条目（category含risk_level的条目）
3. 按风险等级排序展示
4. RiskLevelTag标识等级
```

### 4.6 合规性审查页面 <span style="color:yellow">（修改）</span>

路径：`src/views/ai-assistant/compliance/index.vue`

**修改内容**：从Mock改为调用检查模块的合规维度数据

**核心交互**：
```
1. 选择项目
2. 调用GET /api/ai-assistant/check/{id}获取检查报告
3. 筛选dimension=comply的检查条目
4. 按合规状态分组展示（通过/不通过/警告）
```

### 4.7 API文件 <span style="color:yellow">（修改）</span>

路径：`src/api/ai-assistant/index.js`

**修改内容**：移除全部Mock数据和mockDelay/mockPageQuery函数，替换为真实request调用

```javascript
import request from '@/utils/request'

// 招标文件解析
export function listParseFiles(query) {
  return request({ url: '/api/ai-assistant/parse/list', method: 'get', params: query })
}
export function getParseResult(id) {
  return request({ url: `/api/ai-assistant/parse/${id}`, method: 'get' })
}
export function startParse(data) {
  return request({ url: '/api/ai-assistant/parse/upload', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data' } })
}
export function reparse(id) {
  return request({ url: `/api/ai-assistant/parse/${id}/reparse`, method: 'post' })
}
export function deleteParseResult(id) {
  return request({ url: `/api/ai-assistant/parse/${id}`, method: 'delete' })
}

// 投标文件生成
export function listGenerateTasks(query) {
  return request({ url: '/api/ai-assistant/generate/list', method: 'get', params: query })
}
export function getGenerateDetail(id) {
  return request({ url: `/api/ai-assistant/generate/${id}`, method: 'get' })
}
export function startGenerate(data) {
  return request({ url: '/api/ai-assistant/generate/start', method: 'post', data })
}
export function regenerateSection(taskId, sectionId) {
  return request({ url: `/api/ai-assistant/generate/${taskId}/section/${sectionId}/regenerate`, method: 'post' })
}
export function exportGenerateDoc(id) {
  return request({ url: `/api/ai-assistant/generate/${id}/export`, method: 'post', responseType: 'blob' })
}

// 投标文件检查
export function listCheckReports(query) {
  return request({ url: '/api/ai-assistant/check/list', method: 'get', params: query })
}
export function getCheckResult(id) {
  return request({ url: `/api/ai-assistant/check/${id}`, method: 'get' })
}
export function startCheck(data) {
  return request({ url: '/api/ai-assistant/check/start', method: 'post', data })
}
export function fixCheckItem(id) {
  return request({ url: `/api/ai-assistant/check/item/${id}/fix`, method: 'put' })
}
export function getCheckHistory(id) {
  return request({ url: `/api/ai-assistant/check/${id}/history`, method: 'get' })
}
```

### 4.8 通用组件 <span style="color:yellow">（引用）</span>

| 组件 | 路径 | 功能 | 复用说明 |
|------|------|------|----------|
| StatCard | components/ai-assistant/ | 统计卡片 | 解析/生成/检查页面复用 |
| PageHeader | components/ai-assistant/ | 页面标题栏 | 所有页面复用 |
| StepBar | components/ai-assistant/ | 步骤条 | 解析/生成/检查进度展示 |
| FileStatusTag | components/ai-assistant/ | 文件状态标签 | 解析列表 |
| RiskLevelTag | components/ai-assistant/ | 风险等级标签 | 风险/解析页面 |
| ScoreBar | components/ai-assistant/ | 评分进度条 | 检查/解析页面 |
| SectionBlock | components/ai-assistant/ | 章节块 | 生成页面 |
| DeviationTag | components/ai-assistant/ | 偏离状态标签 | 偏离表/生成页面 |
| SeverityTag | components/ai-assistant/ | 严重程度标签 | 检查页面 |
| EmptyState | components/ai-assistant/ | 空状态提示 | 所有页面 |
| SseClient | utils/sseClient.js | SSE流式请求封装 | AI对话流式响应 **（引用AI对话系统）** |
| MarkdownRenderer | components/common/ | Markdown渲染 | AI对话消息渲染 **（引用AI对话系统）** |

## 5. 接口定义

### 5.1 招标文件解析接口

**上传并解析**：
```
POST /api/ai-assistant/parse/upload
Content-Type: multipart/form-data
file: (binary .docx/.pdf)
projectId: 123456

响应：{ code: 200, data: { id: 1, projectId: 123456, fileName: "招标文件.docx", status: 0 } }
```

**解析结果列表**：
```
GET /api/ai-assistant/parse/list?pageNum=1&pageSize=10&projectId=123456

响应：{ code: 200, rows: [{ id, projectId, fileName, status, projectName, bidNo, createTime }], total: 5 }
```

**解析结果详情**：
```
GET /api/ai-assistant/parse/1

响应：{
  code: 200,
  data: {
    id: 1, projectId: 123456, fileName: "招标文件.docx", status: 2,
    projectName: "某市政道路改造工程", bidNo: "SZGC-2026-0524-001",
    budget: "3,160万元", deadline: "2026-06-15", evalMethod: "综合评估法",
    qualification: "市政公用工程施工总承包一级及以上",
    items: [
      { id: 1, category: "qualification", title: "施工总承包资质", content: "...", sourceRef: "§4.1.2", confidence: "高" },
      { id: 2, category: "rejection", title: "废标条款：缺少签字页", content: "...", sourceRef: "§3.2.4", riskLevel: "high" },
      { id: 3, category: "scoring", title: "商务标（报价）", content: "40分", sourceRef: "§5.1" }
    ]
  }
}
```

### 5.2 投标文件生成接口

**启动生成**：
```
POST /api/ai-assistant/generate/start
{ projectId: 123456, templateId: 100, parseResultId: 1, taskName: "某市政道路改造工程投标文件" }

响应：{ code: 200, data: { id: 1, taskName: "...", status: 0, sections: [{ id: 1, sectionKey: "cover", sectionTitle: "封面", aiGenerated: false, status: 0 }] } }
```

**生成任务详情**：
```
GET /api/ai-assistant/generate/1

响应：{
  code: 200,
  data: {
    id: 1, taskName: "...", status: 2, progress: 100,
    sections: [
      { id: 1, sectionKey: "cover", sectionTitle: "封面及授权声明", chapter: "第一章", aiGenerated: false, status: 2, content: "..." },
      { id: 2, sectionKey: "letter", sectionTitle: "投标函", chapter: "第一章", aiGenerated: true, status: 2, content: "..." },
      { id: 3, sectionKey: "deviation", sectionTitle: "偏离表", chapter: "第二章", aiGenerated: true, status: 2, content: "..." }
    ]
  }
}
```

### 5.3 投标文件检查接口

**启动检查**：
```
POST /api/ai-assistant/check/start
{ projectId: 123456, docName: "bid_doc_123456" }

响应：{ code: 200, data: { id: 1, projectId: 123456, status: 0 } }
```

**检查报告详情**：
```
GET /api/ai-assistant/check/1

响应：{
  code: 200,
  data: {
    id: 1, projectId: 123456, totalScore: 82, errorCount: 3, warnCount: 4, okCount: 3, status: 2,
    dimensions: [
      { dimension: "complete", name: "完整性检查", score: 95, issueCount: 1 },
      { dimension: "consist", name: "一致性检查", score: 78, issueCount: 2 },
      { dimension: "comply", name: "合规性审查", score: 70, issueCount: 3 }
    ],
    items: [
      { id: 1, dimension: "comply", severity: "high", title: "缺少法定代表人签字页", detail: "...", fixSuggestion: "补充签字并盖章", isFixed: 0 },
      { id: 2, dimension: "consist", severity: "high", title: "施工进度计划总工期超标", detail: "...", fixSuggestion: "压缩工期至18个月以内", isFixed: 0 }
    ]
  }
}
```

## 6. 开发任务

| 任务 | 优先级 | 依赖 |
|------|--------|------|
| 执行DDL（6张新表） | P0 | 无 |
| 创建BidDocParseResult/BidDocParseItem实体和Mapper | P0 | DDL |
| 创建BidDocParseServiceImpl（上传+AI解析+结果管理） | P0 | 实体+Mapper |
| 创建BidDocParseController | P0 | Service |
| 创建BidDocGenerateTask/BidDocGenerateSection实体和Mapper | P0 | DDL |
| 创建BidDocGenerateServiceImpl（模板匹配+AI生成+偏离表+导出） | P0 | 实体+Mapper |
| 创建BidDocGenerateController | P0 | Service |
| 创建BidDocCheckReport/BidDocCheckItem实体和Mapper | P0 | DDL |
| 创建BidDocCheckServiceImpl（6维度检查+评分+报告） | P0 | 实体+Mapper |
| 创建BidDocCheckController | P0 | Service |
| 修改AiModelService增加businessContext参数 | P0 | AI对话系统 |
| 修改ChatController增加businessType/businessId参数 | P0 | AiModelService |
| 修改前端ai-assistant/index.js替换Mock为真实API | P0 | 后端接口 |
| 修改parse/index.vue对接真实接口 | P0 | API |
| 修改generate/index.vue对接真实接口 | P0 | API |
| 修改check/index.vue对接真实接口 | P0 | API |
| 修改deviation/index.vue对接真实接口 | P1 | API |
| 修改risk/index.vue对接真实接口 | P1 | API |
| 修改compliance/index.vue对接真实接口 | P1 | API |
| 新增FileUploadSection/ParseResultPanel等子组件 | P0 | 页面 |
| 新增TemplateSelectModal/SectionList/SectionEditor等子组件 | P0 | 页面 |
| 新增DimensionCard/IssueList/IssueDetail等子组件 | P0 | 页面 |
| 接口测试 | P0 | 全部后端 |
| 集成测试 | P1 | 全部前后端 |

## 7. 附录

### 7.1 业务规则编号

| 编号 | 规则 | 说明 |
|------|------|------|
| R01 | 解析文件格式限制 | 仅支持.docx/.pdf，单文件≤50MB |
| R02 | 解析状态流转 | 待解析→解析中→已完成/失败，不可逆 |
| R03 | 生成依赖解析 | 启动生成任务前必须存在已完成的解析结果 |
| R04 | 模板匹配优先 | 根据解析结果的行业/项目类型自动匹配推荐模板 |
| R05 | 章节逐个生成 | AI章节按顺序生成，非AI章节直接复制模板 |
| R06 | 生成完成创建协同文档 | 全部章节完成后自动创建bid_collab_document |
| R07 | 检查依赖文档 | 启动检查前必须存在协同文档且有版本内容 |
| R08 | 检查维度固定 | 6个维度：完整性/一致性/常见错误/合规性/敏感信息/评分点 |
| R09 | 检查评分规则 | 各维度0-100分，总评分=各维度加权平均 |
| R10 | 问题修复标记 | 标记已修复不重新检查，需重新启动检查任务 |
| R11 | 逻辑删除 | 所有删除操作置is_valid=0，不物理删除 |
| R12 | AI调用容错 | AI调用失败不中断主流程，标记状态为失败 |
| R13 | 对话上下文注入 | 业务对话自动注入对应业务数据作为System Prompt |
| R14 | MCP数据持久化安全 | AI禁止直连数据库，MCP工具通过Java后端REST API中转 |
| R15 | 偏离表自动生成 | 偏离表基于解析结果的资格要求+企业信息自动对比生成 |

### 7.2 解析状态枚举

| 状态值 | 说明 |
|--------|------|
| 0 | 待解析 |
| 1 | 解析中 |
| 2 | 已完成 |
| 3 | 失败 |

### 7.3 解析条目类别枚举

| category | 说明 |
|----------|------|
| qualification | 资格要求 |
| requirement | 响应要求 |
| scoring | 评分标准 |
| rejection | 废标条款 |
| document | 需提交文件 |
| contract | 合同条款 |
| payment | 付款条件 |

### 7.4 检查维度枚举

| dimension | 说明 |
|-----------|------|
| complete | 完整性检查 |
| consist | 一致性检查 |
| error | 常见错误检测 |
| comply | 合规性审查 |
| sensitive | 敏感信息检查 |
| score | 评分点覆盖分析 |

### 7.5 严重程度枚举

| severity | 说明 |
|----------|------|
| high | 严重（可能导致废标） |
| med | 警告（需修正但不影响有效性） |
| low | 提示（建议优化） |

### 7.6 生成章节标识枚举

| sectionKey | 说明 | 默认AI生成 |
|------------|------|-------------|
| cover | 封面及授权声明 | 否 |
| letter | 投标函 | 是 |
| biz | 商务响应条款 | 是 |
| deviation | 偏离表 | 是 |
| cert | 企业资质文件 | 是 |
| perf | 企业业绩证明 | 是 |
| team | 项目班子人员 | 是 |
| tech | 技术方案总述 | 是 |
| plan | 施工进度计划 | 是 |
| quality | 质量保证措施 | 否 |
| safety | 安全文明施工方案 | 否 |
| bim | BIM应用方案 | 否 |
| price | 工程量清单及报价 | 是 |

### 7.7 参考文档

- [概要设计]AI智能助手（PC端）
- [详细设计]AI对话系统
- [售前需求]AI智能标书 / 招标文件智能解析 / 投标文件智能生成 / 投标文件智能检查
- RuoYi业务模块开发规范
- LIMS数据库设计规范 / LIMS接口设计规范
- AI提取信息Demo详细设计
- RAG知识库Demo README
