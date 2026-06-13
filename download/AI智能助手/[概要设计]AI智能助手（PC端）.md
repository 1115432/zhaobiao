# [概要设计]AI智能助手（PC端）

## 1. 现状与实施路径

### 1.1 当前现状

当前系统已实现AI对话系统（ai_chat模块），具备多模型对话、MCP工具调用、Skill/Rule管理等基础AI能力。招投标业务侧已建成投标项目管理（bid_project）、知识库资料（bid_knowledge_item）、标书模板（bid_template）、文档版本（bid_doc_version）、协同编辑（bid_collab_document）、审批流程（bid_approval_flow）等核心表结构与业务接口。

前端已有ai-assistant目录结构（check/generate/parse等子页面占位），但尚无AI智能助手相关的业务功能实现。

现有可复用基础设施：
- AI对话系统：会话管理、消息持久化、流式输出、MCP工具调用、模型配置
- 知识库：bid_knowledge_item表及资料管理接口
- 标书模板：bid_template表及模板管理接口
- 文件管理：统一上传/下载服务、bid_doc_version版本管理
- 协同编辑：bid_collab_document及Yjs实时同步
- 审批流程：bid_approval_flow模板化审批
- 用户认证与权限体系（sys_user、sys_role、sys_menu等）

### 1.2 需求差异

| 对比项 | 现有情况 | 本次需求 |
|--------|----------|----------|
| 招标文件解析 | 无 | 上传招标文件→AI自动解析提取关键信息（资质要求、评分标准、技术参数、商务条款）→结构化展示→生成解析报告 |
| 投标文件生成 | 仅有模板管理 | 基于解析结果+知识库+模板→AI智能生成投标文件各章节→人工编辑确认→版本管理→提交审批 |
| 文件智能检查 | 无 | 上传投标文件→AI自动检查合规性（资质响应、评分项覆盖、格式规范、遗漏项）→生成检查报告→标注问题位置 |
| AI与业务联动 | AI对话为通用对话 | AI助手深度嵌入招投标业务流程，解析结果驱动生成，生成结果触发检查，形成闭环 |

### 1.3 实现路径

1. **数据库建表**：新建bid_doc_parse_result（解析结果）、bid_doc_parse_item（解析条目）、bid_doc_check_report（检查报告）、bid_doc_check_item（检查条目）、bid_doc_generate_task（生成任务）、bid_doc_generate_section（生成章节）六张核心表，遵循公共字段规范。
2. **后端接口开发**：按Controller→Service→DAO三层架构，为解析、生成、检查三个模块开发业务接口，AI调用复用现有ai_chat模块的模型配置与流式输出能力。
3. **前端页面开发**：基于Vue3+Quasar，实现招标文件解析（上传→解析→结果展示）、投标文件生成（配置→生成→编辑→版本）、文件智能检查（上传→检查→报告→修复）三个核心页面。
4. **AI业务闭环**：实现"解析→生成→检查"的完整业务链路，解析结果作为生成输入，生成结果作为检查输入，检查问题可回溯到生成环节修复。

## 2. 业务设计方案

### 2.1 核心规则

1. **解析规则**：招标文件上传后，AI按"资质要求、评分标准、技术参数、商务条款、项目概况"五大维度自动解析，每项提取为结构化条目（条目类型、原文引用、AI解读、响应要求）。解析结果与项目关联，同一文件可重复解析但保留最新结果。
2. **生成规则**：投标文件生成基于"解析结果+知识库匹配+模板填充"三源驱动。AI按章节逐一生成内容，每章节生成后用户可在线编辑确认。全部章节确认后合并为完整文档并创建版本快照。生成过程支持中断续传。
3. **检查规则**：文件检查按"资质响应完整性、评分项覆盖率、格式规范性、内容一致性、遗漏项检测"五类维度执行。每条检查结果标注严重级别（严重/警告/提示）、问题位置（章节/段落）、修改建议。检查报告可导出。
4. **版本管理规则**：每次生成或编辑后自动创建版本快照，版本号自增。支持版本对比（diff），历史版本可回溯但不可修改。提交审批时锁定当前版本。
5. **知识库联动规则**：生成时自动从bid_knowledge_item中按行业、类型匹配相关资料，匹配结果作为AI生成的参考上下文。用户可手动补充或排除推荐资料。
6. **模板适配规则**：生成时优先使用与招标文件行业类型匹配的bid_template模板，模板定义章节结构与占位符，AI填充具体内容。无匹配模板时AI按通用结构生成。
7. **审批联动规则**：生成完成且检查通过的文档可提交审批，复用现有bid_approval_flow审批流程。审批驳回后修改内容自动创建新版本。

### 2.2 覆盖场景

- **场景1：招标文件解析**：用户上传招标PDF/Word→AI解析→展示结构化结果→用户确认/修正解析条目→解析结果入库关联项目。
- **场景2：投标文件生成**：用户选择项目+模板→系统加载解析结果与知识库推荐→AI逐章生成→用户逐章编辑确认→合并文档→创建版本。
- **场景3：文件智能检查**：用户上传待检投标文件→AI五维检查→生成检查报告→标注问题→用户按建议修复→重新检查。
- **场景4：解析驱动生成**：解析结果自动映射为生成任务的输入参数，资质要求→资质响应章节，评分标准→技术方案章节，商务条款→商务响应章节。
- **场景5：检查驱动修复**：检查发现遗漏评分项→定位到对应章节→AI自动补充响应内容→用户确认→更新版本。
- **场景6：知识库推荐**：生成技术方案章节时→系统按行业+技术关键词检索知识库→推荐相关案例/标准→用户采纳后注入AI上下文。
- **场景7：版本对比**：用户选择两个版本→系统diff对比→高亮差异→辅助审核决策。
- **场景8：审批提交**：检查通过→提交审批→审批流程启动→审批结果回写文档状态。

## 3. 系统架构图

```text
+------------------------------------------------------------------+
|                    Vue3 + Quasar 前端                             |
|  +----------------+  +----------------+  +------------------+     |
|  | 招标文件解析   |  | 投标文件生成   |  | 文件智能检查     |     |
|  | 上传/解析/结果 |  | 配置/生成/编辑 |  | 上传/检查/报告   |     |
|  +-------+--------+  +-------+--------+  +--------+---------+    |
|          |                   |                     |              |
+----------+-------------------+---------------------+--------------+
           |                   |                     |
           v                   v                     v
+------------------------------------------------------------------+
|                    API Gateway / Controller                       |
|  DocParseController | DocGenerateController | DocCheckController |
+------------------------------------------------------------------+
           |                   |                     |
           v                   v                     v
+---------------------------+  +---------------------------+
|    解析服务层             |  |    生成服务层             |
|  DocParseService          |  |  DocGenerateService       |
|  DocParseItemService      |  |  DocGenerateSectionService|
+-------------+-------------+  +-------------+-------------+
              |                              |
+---------------------------+  +---------------------------+
|    检查服务层             |  |    版本/审批服务          |
|  DocCheckService          |  |  复用BidDocVersionService |
|  DocCheckItemService      |  |  复用BidApprovalFlowService|
+-------------+-------------+  +-------------+-------------+
              |                              |
              v                              v
+------------------------------------------------------------------+
|                      数据访问层 (DAO)                              |
|  DocParseResultDao | DocParseItemDao | DocCheckReportDao         |
|  DocCheckItemDao   | DocGenerateTaskDao | DocGenerateSectionDao  |
|  复用: BidKnowledgeItemDao | BidTemplateDao | BidProjectDao      |
+------------------------------------------------------------------+
              |                              |
              v                              v
+---------------------------+  +---------------------------+
|      MySQL 数据库         |  |    AI模型服务（复用）     |
|  解析/检查/生成业务表     |  |  DeepSeek / GLM / Kimi   |
|  复用: knowledge/template |  |  通过ai_chat模块调用      |
+---------------------------+  +---------------------------+
```

## 4. 数据流图

### 4.1 AI智能助手主流程

```text
                    [用户选择项目]
                          |
              +-----------+-----------+
              |                       |
              v                       v
  +-----------------------+   +-----------------------+
  | 路径A: 招标文件解析   |   | 路径B: 文件智能检查   |
  | 上传招标文件          |   | 上传投标文件          |
  +-----------+-----------+   +-----------+-----------+
              |                           |
              v                           v
  +-----------------------+   +-----------------------+
  | AI解析五大维度        |   | AI五维合规检查        |
  | 资质/评分/技术/商务   |   | 资质/评分/格式/一致   |
  +-----------+-----------+   +-----------+-----------+
              |                           |
              v                           v
  +-----------------------+   +-----------------------+
  | 结构化解析结果入库    |   | 检查报告+问题标注     |
  | 关联项目              |   | 严重/警告/提示分级    |
  +-----------+-----------+   +-----------+-----------+
              |                           |
              v                           |
  +-----------------------+               |
  | 投标文件生成          |               |
  | 解析结果+知识库+模板  |               |
  +-----------+-----------+               |
              |                           |
              v                           |
  +-----------------------+               |
  | AI逐章生成内容        |               |
  | 用户逐章编辑确认      |               |
  +-----------+-----------+               |
              |                           |
              v                           |
  +-----------------------+               |
  | 合并文档+创建版本     |---+           |
  +-----------------------+   |           |
                              |           |
                              v           v
                    +-----------------------+
                    |  文件智能检查         |
                    |  (生成结果自动触发)   |
                    +-----------+-----------+
                                |
                    +-----------+-----------+
                    |                       |
               (检查通过)             (检查有问题)
                    |                       |
                    v                       v
          +----------------+    +-----------------------+
          | 提交审批       |    | 按建议修复→重新生成   |
          | 复用审批流程   |    | →更新版本→重新检查   |
          +----------------+    +-----------------------+
```

### 4.2 招标文件解析流程

```text
[上传招标文件] --> [文件格式校验] --> [AI调用解析] --> [结构化提取]
                      |                                |
           (格式不支持) v                     (解析失败) v
           [返回错误提示]                    [记录失败日志,提示重试]
                                                |
                                    (解析成功)  v
                                    [用户确认/修正条目]
                                           |
                                           v
                                    [解析结果入库,关联项目]
```

### 4.3 投标文件生成流程

```text
[选择项目+模板] --> [加载解析结果] --> [知识库推荐匹配] --> [AI逐章生成]
                                                              |
                                                 (每章生成后)  v
                                                 [用户编辑确认] --+
                                                              |  |
                                                 (全部确认)   |  | (需修改)
                                                              |  v
                                                              | [AI重新生成该章]
                                                              v
                                                 [合并文档+创建版本快照]
```

### 4.4 文件智能检查流程

```text
[上传投标文件] --> [AI五维检查] --> [生成检查报告]
                                       |
                           +-----------+-----------+
                           |                       |
                    (无严重问题)             (有严重问题)
                           |                       |
                           v                       v
                   [标记检查通过]          [标注问题位置+修改建议]
                           |                       |
                           v                       v
                   [可提交审批]            [用户修复→重新检查]
```

## 5. 数据模型设计

### 5.1 bid_doc_parse_result（解析结果表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| file_url | varchar(500) | 招标文件URL |
| file_name | varchar(255) | 招标文件名 |
| parse_status | tinyint | 解析状态：1-解析中，2-已完成，3-失败 |
| summary | text | AI生成的文件摘要 |
| total_items | int | 解析条目总数 |
| model_code | varchar(20) | 使用的AI模型标识 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.2 bid_doc_parse_item（解析条目表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| parse_id | bigint | 关联解析结果ID |
| item_type | varchar(30) | 条目类型：qualification/scoring/technical/commercial/overview |
| original_text | text | 原文引用 |
| ai_interpretation | text | AI解读内容 |
| response_requirement | text | 响应要求描述 |
| severity | tinyint | 重要级别：1-必须响应，2-建议响应，3-可选响应 |
| sort_order | int | 排序号 |
| is_confirmed | tinyint(1) | 用户是否已确认 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.3 bid_doc_check_report（检查报告表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| file_url | varchar(500) | 被检查文件URL |
| file_name | varchar(255) | 被检查文件名 |
| doc_version_id | bigint | 关联文档版本ID（可为空） |
| check_status | tinyint | 检查状态：1-检查中，2-已完成，3-失败 |
| total_score | int | 综合评分（0-100） |
| serious_count | int | 严重问题数 |
| warning_count | int | 警告问题数 |
| info_count | int | 提示问题数 |
| model_code | varchar(20) | 使用的AI模型标识 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.4 bid_doc_check_item（检查条目表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| report_id | bigint | 关联检查报告ID |
| check_type | varchar(30) | 检查类型：qualification_coverage/scoring_coverage/format_compliance/content_consistency/omission_detection |
| severity | tinyint | 严重级别：1-严重，2-警告，3-提示 |
| chapter_location | varchar(200) | 问题所在章节 |
| paragraph_location | varchar(500) | 问题所在段落描述 |
| issue_description | text | 问题描述 |
| suggestion | text | 修改建议 |
| is_fixed | tinyint(1) | 是否已修复 |
| sort_order | int | 排序号 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.5 bid_doc_generate_task（生成任务表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| parse_id | bigint | 关联解析结果ID |
| template_id | bigint | 关联模板ID（可为空） |
| task_status | tinyint | 任务状态：1-生成中，2-已完成，3-已中断，4-失败 |
| total_sections | int | 总章节数 |
| completed_sections | int | 已完成章节数 |
| model_code | varchar(20) | 使用的AI模型标识 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.6 bid_doc_generate_section（生成章节表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| task_id | bigint | 关联生成任务ID |
| section_name | varchar(200) | 章节名称 |
| section_type | varchar(30) | 章节类型：qualification_response/scoring_response/technical_solution/commercial_response/overview/attachment |
| content | longtext | AI生成的章节内容 |
| knowledge_refs | text | 引用的知识库资料ID列表（JSON数组） |
| generate_status | tinyint | 生成状态：1-待生成，2-生成中，3-已生成，4-已确认，5-需修改 |
| sort_order | int | 排序号 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint(20) | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint(20) | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint(20) | 租户ID |

### 5.7 复用表 — 不新建

| 表名 | 用途 |
|------|------|
| bid_knowledge_item | 生成时匹配推荐知识库资料 |
| bid_template | 生成时提供章节结构与占位符 |
| bid_doc_version | 生成完成后创建版本快照 |
| bid_project | 关联项目基本信息 |
| ai_model_config | 复用AI模型配置与调用能力 |

## 6. 接口设计

### 6.1 招标文件解析接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/doc-parse/upload | POST | 上传招标文件并触发AI解析 |
| /api/doc-parse/result/{projectId} | GET | 获取项目的解析结果 |
| /api/doc-parse/item/list/{parseId} | GET | 获取解析条目列表 |
| /api/doc-parse/item/update | PUT | 用户修正解析条目 |
| /api/doc-parse/item/confirm/{id} | PUT | 确认解析条目 |
| /api/doc-parse/retry/{parseId} | POST | 重新解析 |

### 6.2 投标文件生成接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/doc-generate/task/create | POST | 创建生成任务（关联项目+解析结果+模板） |
| /api/doc-generate/task/list | GET | 获取生成任务列表 |
| /api/doc-generate/section/list/{taskId} | GET | 获取任务章节列表 |
| /api/doc-generate/section/generate/{id} | POST | 触发AI生成单章节内容 |
| /api/doc-generate/section/update | PUT | 用户编辑章节内容 |
| /api/doc-generate/section/confirm/{id} | PUT | 确认章节内容 |
| /api/doc-generate/merge/{taskId} | POST | 合并所有章节为完整文档 |
| /api/doc-generate/knowledge/recommend/{taskId} | GET | 获取知识库推荐资料 |
| /api/doc-generate/knowledge/adopt | POST | 采纳/排除知识库推荐 |

### 6.3 文件智能检查接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/doc-check/upload | POST | 上传投标文件并触发AI检查 |
| /api/doc-check/report/{projectId} | GET | 获取项目的检查报告 |
| /api/doc-check/item/list/{reportId} | GET | 获取检查条目列表 |
| /api/doc-check/item/fix/{id} | PUT | 标记检查条目为已修复 |
| /api/doc-check/retry/{reportId} | POST | 重新检查 |
| /api/doc-check/report/export/{reportId} | POST | 导出检查报告 |

### 6.4 版本与审批接口（复用）

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/doc-version/create | POST | 创建文档版本快照（复用bid_doc_version） |
| /api/doc-version/diff | GET | 版本对比（复用bid_doc_version） |
| /api/approval/submit | POST | 提交审批（复用bid_approval_flow） |

## 7. 约束与限制

- 招标文件支持格式：PDF、DOCX，单文件最大100MB
- 投标文件检查支持格式：PDF、DOCX
- 解析条目类型固定五种：qualification/scoring/technical/commercial/overview
- 检查维度固定五种：qualification_coverage/scoring_coverage/format_compliance/content_consistency/omission_detection
- 生成章节类型固定六种：qualification_response/scoring_response/technical_solution/commercial_response/overview/attachment
- AI解析首次响应时间不超过5秒
- AI检查首次响应时间不超过5秒
- 解析结果同一文件重复解析覆盖旧结果
- 检查报告同一文件保留历史记录不覆盖
- 生成任务支持中断后续传
- 所有Long类型ID字段使用@JsonFormat(shape=STRING)注解
- 所有DAO使用JdbcTemplate + 手写RowMapper
- AI调用复用ai_chat模块的模型配置与流式输出能力，不单独配置
