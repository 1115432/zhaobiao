# [概要设计]AI智能招投标成本核控综合管理平台

## 1. 现状与实施路径

### 1.1 当前现状

当前系统（ry_vue）已基于若依框架完成基础权限管理模块（用户、角色、菜单、部门等），并已搭建招投标业务的基础数据表结构和基础增删改查接口。前端使用Vue2 + Element UI，后端使用Spring Boot + MyBatis + JdbcTemplate。

现有已实现的业务模块：
- 项目管理：bid_project/bid_project_member/bid_project_milestone/bid_project_status_log 四张表及对应Controller
- 知识库管理：bid_knowledge_item/bid_template/bid_template_category/bid_template_copy 四张表及对应Controller
- 竞对管理：bid_competitor/bid_competitor_bid_record 两张表及对应Controller
- 待办任务：bid_todo_task 表及对应接口
- 消息中心：bid_user_message 表及对应接口
- 统计导出：bid_stat_export_log 表及对应接口
- 工作台：overview/deadline/todos/projects 四个聚合接口

现有可复用的基础设施：
- 用户认证与权限体系（sys_user、sys_role、sys_menu等）
- 统一文件上传/下载服务（CommonController）
- 操作日志记录机制（sys_oper_log）
- 后端技术栈：Spring Boot + MyBatis + JdbcTemplate + ManagerSnowflakeIdGenerator
- 前端技术栈：Vue2 + Element UI

### 1.2 需求差异

| 对比项 | 现有情况 | 本次需求 |
|--------|----------|----------|
| AI标书解析 | 无 | 上传招标文件，AI自动解析提取关键信息（资质要求、评分标准、技术参数等） |
| AI合规检查 | 无 | AI自动检查投标文件与招标要求的合规性，输出合规报告 |
| AI偏差分析 | 无 | AI对比分析投标文件与招标文件之间的偏差项，标注风险等级 |
| AI风险预警 | 无 | AI识别投标过程中的风险因素（资质不符、报价偏差、工期冲突等） |
| AI文件生成 | 无 | AI根据招标要求和知识库内容自动生成投标文件（技术标/商务标/资格标） |
| AI竞对分析 | 无 | AI基于竞对企业数据和投标记录，分析竞争态势和中标概率 |
| AI知识图谱 | 无 | 构建招投标领域知识图谱，支持关联查询和智能推荐 |
| AI中标预测 | 无 | 基于历史数据和多维因素，AI预测项目中标概率 |
| AI智能问答 | 无 | 基于知识库的招投标领域智能问答 |
| AI方案推荐 | 无 | AI根据项目特征推荐最优投标方案和策略 |
| AI训练优化 | 无 | 用户反馈和标注数据用于优化AI模型表现 |
| 成本核控 | 无 | 投标成本自动核算与管控，关联预算与实际成本 |

### 1.3 实现路径

1. **AI能力集成**：复用AI对话系统的模型调用框架（AiModelService），集成DeepSeek/GLM/Kimi等模型，为招投标各AI功能提供统一的模型调用入口。
2. **AI助手模块开发**：开发标书解析、合规检查、偏差分析、风险预警、文件生成五个AI助手功能，每个功能对应独立的前端页面和后端服务。
3. **AI扩展模块开发**：开发竞对分析、知识图谱、中标预测、智能问答、方案推荐、训练优化六个AI扩展功能。
4. **成本核控模块开发**：开发投标成本核算、预算对比、成本预警等成本管控功能。
5. **知识库增强**：扩展现有知识库管理，支持AI训练数据标注、知识图谱构建、智能检索。
6. **前端页面开发**：基于Vue2 + Element UI，实现AI助手（6个子页面）、AI扩展（6个子页面）、成本核控等页面。

## 2. 业务设计方案

### 2.1 核心规则

1. **AI标书解析规则**：用户上传招标文件（PDF/Word），AI自动提取关键信息包括：项目概况、资质要求、评分标准、技术参数、商务条款、工期要求。解析结果以结构化JSON存储，支持人工修正。
2. **AI合规检查规则**：基于解析后的招标要求，AI逐项检查投标文件的合规性，输出合规/不合规/部分合规三级结论，并给出整改建议。
3. **AI偏差分析规则**：AI对比投标文件与招标文件，识别技术偏差、商务偏差、资质偏差，按风险等级（高/中/低）排序输出。
4. **AI风险预警规则**：AI识别投标全流程中的风险因素，包括资质不符风险、报价偏差风险、工期冲突风险、法律合规风险，实时推送预警消息。
5. **AI文件生成规则**：AI根据招标要求和知识库模板，自动生成技术标、商务标、资格标三类投标文件。生成内容需经人工审核确认后方可定稿。
6. **AI竞对分析规则**：基于bid_competitor和bid_competitor_bid_record数据，AI分析竞对企业的优势/劣势、历史中标率、报价策略，输出竞争态势报告。
7. **成本核控规则**：投标成本自动核算，关联bid_project.budget字段，对比预算与实际成本，超预算时自动预警并推送待办任务。
8. **知识库引用规则**：AI生成内容时引用bid_knowledge_item中的知识条目，引用后自动增加ref_count计数，确保可追溯。
9. **模板复用规则**：AI文件生成优先引用bid_template中的活跃模板，通过bid_template_copy记录每次引用副本。
10. **数据安全规则**：AI禁止直连数据库，所有数据操作通过Java后端REST API中转。投标文件生成需经审批流程，未经审核不可对外提交。

### 2.2 覆盖场景

- **场景1：标书解析**：用户上传招标PDF→AI解析提取关键信息→结构化展示解析结果→用户确认或修正→解析结果存入知识库。
- **场景2：合规检查**：用户上传投标文件→AI对照招标要求逐项检查→输出合规报告（合规/不合规/部分合规）→标注整改建议。
- **场景3：偏差分析**：AI对比招标文件与投标文件→识别技术/商务/资质偏差→按风险等级排序→生成偏差分析报告。
- **场景4：风险预警**：项目进入投标流程→AI持续监控风险因素→发现风险自动推送预警消息→关联待办任务。
- **场景5：文件生成**：用户选择项目+文件类型→AI基于招标要求和模板生成初稿→人工审核修改→定稿存档。
- **场景6：竞对分析**：用户选择项目→AI分析竞对企业数据→输出竞争态势报告和中标概率评估。
- **场景7：成本核控**：项目创建时录入预算→投标过程中自动核算成本→超预算预警→推送待办任务给项目经理。
- **场景8：知识库检索**：AI生成内容时自动检索相关知识条目→引用知识增加ref_count→用户也可手动检索知识库。
- **场景9：中标预测**：AI基于历史项目数据、竞对分析、自身优势综合评估→输出中标概率和改进建议。
- **场景10：智能问答**：用户在问答界面输入招投标相关问题→AI基于知识库内容生成回答→支持多轮追问。

## 3. 系统架构图

```text
+---------------------------+     +---------------------------+
|      Vue2 + Element UI    |     |      Vue2 + Element UI    |
|  AI助手(解析/检查/分析/   |     |  AI扩展(竞对/图谱/预测/   |
|  预警/生成) + 成本核控    |     |  问答/推荐/训练)          |
+-------------+-------------+     +-------------+-------------+
              |                                 |
              v                                 v
+-------------------------------------------------------------+
|                    API Gateway / Controller                  |
|  BidParseController | BidCheckController                    |
|  BidDeviationController | BidRiskController                 |
|  BidGenerateController | BidCompeteController               |
|  BidPredictController | BidQaController                    |
|  BidRecommendController | BidTrainController                |
|  BidCostController | BidKnowledgeController（已有）          |
+-------------------------------------------------------------+
              |                                 |
              v                                 v
+---------------------------+     +---------------------------+
|      AI服务层             |     |    业务服务层             |
|  AiModelService（复用）   |     |  BidProjectService（已有）|
|  BidParseService          |     |  BidKnowledgeService（已有）|
|  BidCheckService          |     |  BidCompetitorService（已有）|
|  BidDeviationService      |     |  BidTemplateService（已有） |
|  BidRiskService           |     |  BidCostService            |
|  BidGenerateService       |     |  BidTodoTaskService（已有）|
+-------------+-------------+     +-------------+-------------+
              |                                 |
              v                                 v
+-------------------------------------------------------------+
|                      数据访问层 (DAO)                        |
|  BidProjectDao | BidKnowledgeItemDao | BidCompetitorDao     |
|  BidTemplateDao | BidTodoTaskDao | BidUserMessageDao       |
|  BidCostDao | BidParseResultDao | BidCheckReportDao       |
|  BidRiskAlertDao | BidGenerateTaskDao                       |
+-------------------------------------------------------------+
              |                                 |
              v                                 v
+---------------------------+     +---------------------------+
|       MySQL 数据库        |     |    外部AI模型服务         |
|  项目/知识/竞对/模板/     |     |  DeepSeek / GLM / Kimi   |
|  成本/解析/检查/风险      |     |                           |
+---------------------------+     +---------------------------+
                                        |
                                        v
                              +---------------------------+
                              |    AI对话系统（已存在）    |
                              |  MCP工具 / Skill / Rule   |
                              |  提供AI对话基础能力       |
                              +---------------------------+
```

## 4. 数据流图

### 4.1 AI标书解析主流程

```text
                    [用户上传招标文件]
                          |
                          v
              +-----------------------+
              |  步骤1: 文件上传      |
              |  调用/common/upload   |
              +-----------+-----------+
                          |
                          v
              +-----------------------+
              |  步骤2: AI解析        |
              |  读取文件内容          |
              |  调用AI模型提取信息    |
              +-----------+-----------+
                          |
              (解析成功)  v  (解析失败)
              +-----------+-----------+      +------------------+
              |  步骤3: 结构化存储    |      |  返回错误提示    |
              |  保存解析结果         |      +------------------+
              |  关联bid_project      |
              +-----------+-----------+
                          |
                          v
              +-----------------------+
              |  步骤4: 展示解析结果  |
              |  用户确认/修正        |
              +-----------------------+
                          |
                          v
              +-----------------------+
              |  步骤5: 入库知识库    |
              |  写入bid_knowledge_   |
              |  item（STANDARD类型） |
              +-----------------------+
```

### 4.2 AI文件生成主流程

```text
[用户选择项目+文件类型] --> [加载招标解析结果] --> [检索知识库模板]
                                |                        |
                                v                        v
                     [组装AI生成Prompt]     [引用bid_template模板]
                                |                        |
                                +--------+---------------+
                                         |
                                         v
                              +-----------------------+
                              |  调用AI模型生成初稿   |
                              |  流式输出             |
                              +-----------+-----------+
                                          |
                              +-----------+-----------+
                              |                       |
                     (生成完成)              (生成中断)
                              |                       |
                              v                       v
                  +-----------------------+   +------------------+
                  |  步骤: 保存生成文件   |   |  返回错误提示    |
                  |  写入bid_template_copy|   +------------------+
                  |  关联bid_project      |
                  +-----------+-----------+
                              |
                              v
                  +-----------------------+
                  |  人工审核确认         |
                  |  审核通过后定稿存档   |
                  +-----------------------+
```

### 4.3 成本核控流程

```text
[项目创建录入预算] --> [投标过程成本录入] --> [AI自动核算]
                            |                      |
                            |                      v
                            |           +-----------------------+
                            |           |  对比预算与实际成本   |
                            |           +-----------+-----------+
                            |                       |
                            |              (超预算)  v  (预算内)
                            |           +-----------+-----------+      +--------+
                            |           |  生成预警消息         |      |  正常  |
                            |           |  写入bid_user_message |      +--------+
                            |           |  写入bid_todo_task    |
                            |           +-----------------------+
                            |                      |
                            v                      v
                  +-----------------------+
                  |  项目经理处理预警     |
                  |  调整方案或追加预算   |
                  +-----------------------+
```

### 4.4 AI风险预警流程

```text
[项目进入投标流程] --> [AI持续监控风险因素]
                            |
                            v
               +---------------------------+
               |  多维度风险扫描           |
               |  - 资质匹配度检查         |
               |  - 报价合理性分析         |
               |  - 工期可行性评估         |
               |  - 法律合规性审查         |
               +-----------+---------------+
                           |
               (发现风险)  v  (无风险)
               +-----------+-----------+      +--------+
               |  生成风险预警         |      |  继续  |
               |  写入bid_risk_alert   |      +--------+
               |  推送bid_user_message |
               |  创建bid_todo_task    |
               +-----------------------+
```

## 5. 数据模型设计

### 5.1 bid_project（投标项目表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| project_id | bigint | 项目主键 |
| project_name | varchar(200) | 项目名称 |
| project_code | varchar(50) | 项目编号（唯一） |
| owner_org | varchar(200) | 招标单位 |
| status | varchar(20) | 项目状态（未开始/进行中/已中标/未中标/已归档） |
| progress | int | 完成进度 0-100 |
| deadline | datetime | 投标截止日期 |
| budget | decimal(12,2) | 预算金额（万元） |
| project_type | varchar(50) | 项目类型 |
| project_manager_id | bigint | 项目负责人用户ID |
| remark | text | 项目备注 |
| priority | varchar(10) | 优先级（高/中/低） |
| description | text | 项目描述/摘要 |
| bid_amount | decimal(12,2) | 中标金额（万元） |
| dept_id | bigint | 所属部门ID |
| create_time | datetime | 创建时间 |

### 5.2 bid_knowledge_item（知识库条目表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| item_type | varchar(50) | 条目类型（ARCHIVE/CASE/MATERIAL/STANDARD） |
| title | varchar(255) | 标题 |
| industry | varchar(255) | 行业 |
| project_id | bigint | 关联项目ID |
| status | varchar(50) | 状态 |
| highlight | varchar(255) | 亮点 |
| file_url | varchar(255) | 文件URL |
| file_name | varchar(255) | 文件名 |
| valid_until | date | 有效期至 |
| material_type | varchar(50) | 材料类型 |
| standard_code | varchar(50) | 标准编号 |
| standard_version | varchar(50) | 标准版本 |
| standard_status | varchar(50) | 标准状态 |
| ref_count | int | 引用次数 |
| source_id | bigint | 来源ID |
| create_by | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_by | bigint | 更新人 |
| update_time | datetime | 更新时间 |

### 5.3 bid_competitor（竞对企业表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| company_name | varchar(255) | 企业名称 |
| industry | varchar(255) | 行业 |
| competition_type | varchar(50) | 竞争类型 |
| company_nature | varchar(50) | 企业性质 |
| registered_capital | varchar(50) | 注册资本 |
| advantage | varchar(255) | 优势 |
| weakness | varchar(255) | 劣势 |
| create_by | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_by | bigint | 更新人 |
| update_time | datetime | 更新时间 |

### 5.4 bid_competitor_bid_record（竞对投标记录表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| competitor_id | bigint | 竞对企业ID |
| project_name | varchar(255) | 项目名称 |
| bid_time | date | 投标时间 |
| bid_amount | decimal(18,2) | 投标金额 |
| result | varchar(20) | 中标结果 |
| score | varchar(20) | 评分 |
| create_time | datetime | 创建时间 |

### 5.5 bid_template（投标模板表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| template_name | varchar(255) | 模板名称 |
| category_id | bigint | 分类ID |
| industry | varchar(255) | 行业 |
| template_type | varchar(50) | 模板类型（STANDARD/标准模板） |
| status | varchar(50) | 状态（ACTIVE/DISABLED） |
| file_url | varchar(255) | 文件URL |
| file_name | varchar(255) | 文件名 |
| description | varchar(255) | 描述 |
| ref_count | int | 引用次数 |
| version | int | 版本号 |
| create_by | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_by | bigint | 更新人 |
| update_time | datetime | 更新时间 |

### 5.6 bid_template_category（模板分类表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| category_name | varchar(255) | 分类名称 |
| industry | varchar(255) | 行业 |
| description | varchar(255) | 描述 |
| template_count | int | 模板数量 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |
| create_by | bigint | 创建人 |
| update_by | bigint | 更新人 |

### 5.7 bid_template_copy（模板引用副本表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| template_id | bigint | 源模板ID |
| project_id | bigint | 关联项目ID |
| copy_name | varchar(255) | 副本名称 |
| file_url | varchar(255) | 文件URL |
| file_name | varchar(255) | 文件名 |
| create_by | bigint | 创建人 |
| create_time | datetime | 创建时间 |

### 5.8 bid_project_member（项目成员表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| project_id | bigint | 项目ID |
| user_id | bigint | 用户ID |
| role | varchar(20) | 项目角色（项目经理/投标专员/技术顾问/财务） |
| join_time | datetime | 加入时间 |
| create_time | datetime | 创建时间 |

### 5.9 bid_project_milestone（项目里程碑表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| project_id | bigint | 项目ID |
| name | varchar(100) | 里程碑名称 |
| plan_date | date | 计划日期 |
| actual_date | date | 实际日期 |
| status | varchar(20) | 状态（pending/completed/overdue） |
| create_time | datetime | 创建时间 |

### 5.10 bid_project_status_log（项目状态变更日志表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| project_id | bigint | 项目ID |
| from_status | varchar(20) | 变更前状态 |
| to_status | varchar(20) | 变更后状态 |
| operator_id | bigint | 操作人ID |
| reason | varchar(500) | 变更原因 |
| create_time | datetime | 变更时间 |

### 5.11 bid_todo_task（待办任务表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| task_id | bigint | 主键 |
| user_id | bigint | 目标用户ID |
| task_type | varchar(20) | 任务类型（approval/edit/check/submit） |
| title | varchar(100) | 任务标题 |
| source_id | bigint | 来源业务ID |
| due_time | datetime | 截止时间 |
| status | tinyint(1) | 状态（0待处理 1已完成） |
| create_time | datetime | 创建时间 |

### 5.12 bid_user_message（用户消息表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| message_id | bigint | 主键 |
| user_id | bigint | 目标用户ID |
| message_type | varchar(20) | 消息类型（approval/approval_result/deadline/collab/system） |
| title | varchar(100) | 消息标题 |
| content | text | 消息正文 |
| source_id | bigint | 来源业务ID |
| source_type | varchar(20) | 来源类型 |
| sender | varchar(50) | 发送人 |
| is_read | tinyint(1) | 是否已读 |
| read_time | datetime | 阅读时间 |
| create_time | datetime | 创建时间 |

### 5.13 bid_stat_export_log（统计导出日志表）— 已有

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| operator_id | bigint | 操作人ID |
| export_format | varchar(10) | 导出格式（Excel/PDF） |
| time_range_start | date | 时间范围-起始 |
| time_range_end | date | 时间范围-结束 |
| dept_scope | varchar(500) | 部门范围 |
| file_name | varchar(200) | 生成文件名 |
| create_time | datetime | 导出时间 |

### 5.14 bid_parse_result（标书解析结果表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| file_url | varchar(500) | 原始文件URL |
| file_name | varchar(255) | 原始文件名 |
| parse_status | varchar(20) | 解析状态（parsing/parsed/failed） |
| project_summary | text | 项目概况（AI提取） |
| qualification_req | text | 资质要求（AI提取，JSON格式） |
| scoring_criteria | text | 评分标准（AI提取，JSON格式） |
| technical_params | text | 技术参数（AI提取，JSON格式） |
| commercial_terms | text | 商务条款（AI提取，JSON格式） |
| schedule_req | text | 工期要求（AI提取，JSON格式） |
| raw_ai_response | longtext | AI原始响应 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint | 租户ID |

### 5.15 bid_check_report（合规检查报告表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| parse_result_id | bigint | 关联解析结果ID |
| bid_file_url | varchar(500) | 投标文件URL |
| check_status | varchar(20) | 检查状态（checking/compliant/non_compliant/partial） |
| total_items | int | 检查总项数 |
| compliant_items | int | 合规项数 |
| non_compliant_items | int | 不合规项数 |
| partial_items | int | 部分合规项数 |
| check_detail | longtext | 检查明细（JSON格式） |
| suggestions | text | 整改建议 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint | 租户ID |

### 5.16 bid_risk_alert（风险预警表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| risk_type | varchar(50) | 风险类型（qualification/price/schedule/legal） |
| risk_level | varchar(10) | 风险等级（high/medium/low） |
| risk_title | varchar(200) | 风险标题 |
| risk_description | text | 风险描述 |
| suggestion | text | 应对建议 |
| status | varchar(20) | 处理状态（pending/processing/resolved/ignored） |
| handler_id | bigint | 处理人ID |
| handle_time | datetime | 处理时间 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint | 租户ID |

### 5.17 bid_generate_task（文件生成任务表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| doc_type | varchar(20) | 文件类型（technical/business/qualification） |
| template_id | bigint | 引用模板ID |
| generate_status | varchar(20) | 生成状态（draft/generating/completed/failed） |
| generated_content | longtext | 生成内容 |
| file_url | varchar(500) | 定稿文件URL |
| review_status | varchar(20) | 审核状态（pending/approved/rejected） |
| reviewer_id | bigint | 审核人ID |
| review_time | datetime | 审核时间 |
| review_comment | text | 审核意见 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint | 租户ID |

### 5.18 bid_cost_detail（成本明细表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID（雪花算法） |
| project_id | bigint | 关联项目ID |
| cost_category | varchar(50) | 成本类别（labor/material/equipment/subcontract/management/other） |
| cost_item | varchar(200) | 成本项名称 |
| planned_amount | decimal(12,2) | 计划金额（万元） |
| actual_amount | decimal(12,2) | 实际金额（万元） |
| deviation | decimal(12,2) | 偏差金额（万元） |
| deviation_rate | decimal(5,2) | 偏差率（%） |
| remark | text | 备注 |
| is_valid | tinyint(1) | 是否有效 |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |
| tenant_id | bigint | 租户ID |

**表关系**：
- bid_project 1:N bid_project_member（项目拥有多个成员，通过project_id关联）
- bid_project 1:N bid_project_milestone（项目拥有多个里程碑，通过project_id关联）
- bid_project 1:N bid_project_status_log（项目拥有多条状态变更记录，通过project_id关联）
- bid_project 1:N bid_parse_result（项目拥有多条解析结果，通过project_id关联）
- bid_project 1:N bid_check_report（项目拥有多份合规报告，通过project_id关联）
- bid_project 1:N bid_risk_alert（项目拥有多条风险预警，通过project_id关联）
- bid_project 1:N bid_generate_task（项目拥有多个生成任务，通过project_id关联）
- bid_project 1:N bid_cost_detail（项目拥有多条成本明细，通过project_id关联）
- bid_project 1:N bid_knowledge_item（项目关联多个知识条目，通过project_id关联）
- bid_competitor 1:N bid_competitor_bid_record（竞对企业拥有多条投标记录，通过competitor_id关联）
- bid_template_category 1:N bid_template（分类拥有多个模板，通过category_id关联）
- bid_template 1:N bid_template_copy（模板拥有多个引用副本，通过template_id关联）
- bid_parse_result 1:1 bid_check_report（解析结果关联合规报告，通过parse_result_id关联）

## 6. 接口设计

### 6.1 AI标书解析接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/parse/upload | POST | 上传招标文件并触发AI解析 |
| /api/bid/parse/result/{projectId} | GET | 获取项目解析结果 |
| /api/bid/parse/confirm | PUT | 用户确认/修正解析结果 |

### 6.2 AI合规检查接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/check/submit | POST | 提交投标文件进行合规检查 |
| /api/bid/check/report/{projectId} | GET | 获取合规检查报告 |
| /api/bid/check/detail/{id} | GET | 获取检查明细详情 |

### 6.3 AI偏差分析接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/deviation/analyze | POST | 触发偏差分析（对比招标与投标文件） |
| /api/bid/deviation/result/{projectId} | GET | 获取偏差分析结果 |

### 6.4 AI风险预警接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/risk/scan/{projectId} | POST | 触发风险扫描 |
| /api/bid/risk/list/{projectId} | GET | 获取项目风险列表 |
| /api/bid/risk/handle/{id} | PUT | 处理风险预警 |
| /api/bid/risk/subscribe | POST | 订阅风险预警通知 |

### 6.5 AI文件生成接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/generate/start | POST | 启动文件生成任务 |
| /api/bid/generate/stream/{taskId} | GET | SSE流式获取生成内容 |
| /api/bid/generate/review/{taskId} | PUT | 审核生成文件 |
| /api/bid/generate/finalize/{taskId} | POST | 定稿存档 |

### 6.6 AI竞对分析接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/compete/analyze/{projectId} | POST | 触发竞对分析 |
| /api/bid/compete/report/{projectId} | GET | 获取竞对分析报告 |

### 6.7 AI中标预测接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/predict/{projectId} | POST | 触发中标概率预测 |
| /api/bid/predict/result/{projectId} | GET | 获取预测结果 |

### 6.8 AI智能问答接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/qa/ask | POST | 提交问题（基于知识库回答） |
| /api/bid/qa/stream | GET | SSE流式获取回答 |

### 6.9 AI方案推荐接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/recommend/{projectId} | POST | 获取投标方案推荐 |
| /api/bid/recommend/result/{projectId} | GET | 获取推荐结果 |

### 6.10 成本核控接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bid/cost/detail/{projectId} | GET | 获取项目成本明细 |
| /api/bid/cost/save | POST | 保存成本明细 |
| /api/bid/cost/summary/{projectId} | GET | 获取成本汇总（预算vs实际） |
| /api/bid/cost/alert/{projectId} | GET | 获取成本预警信息 |

### 6.11 已有业务接口 — 已有

| 接口 | 方法 | 说明 |
|------|------|------|
| /project | GET/POST | 项目列表/新增 |
| /project/{id} | GET/PUT/DELETE | 项目详情/修改/删除 |
| /project/{id}/status | PUT | 更新项目状态 |
| /project/{id}/milestones | GET/POST | 里程碑列表/新增 |
| /project/{id}/members | GET/POST | 成员列表/新增 |
| /project/{id}/todos | GET | 项目待办列表 |
| /project/{id}/lifecycle | GET | 项目生命周期 |
| /knowledge/items | GET/POST | 知识条目列表/新增 |
| /knowledge/items/{id} | GET/PUT/DELETE | 知识条目详情/修改/删除 |
| /knowledge/items/{id}/reference | PUT | 引用知识条目 |
| /knowledge/search | GET | 知识库搜索 |
| /knowledge/template | GET/POST | 模板列表/新增 |
| /knowledge/template/{id} | GET/PUT/DELETE | 模板详情/修改/删除 |
| /knowledge/template/{id}/reference | PUT | 引用模板 |
| /knowledge/competitors | GET/POST | 竞对企业列表/新增 |
| /knowledge/competitors/{id} | GET/PUT/DELETE | 竞对企业详情/修改/删除 |
| /knowledge/competitors/{id}/bid-records | GET | 竞对投标记录 |
| /workspace/overview | GET | 工作台概览 |
| /workspace/todos | GET | 待办任务列表 |
| /workspace/projects | GET | 我的项目列表 |
| /workspace/deadline | GET | 即将到期项目 |
| /message/list | GET | 消息列表 |
| /message/{id}/read | PUT | 标记消息已读 |
| /message/unread | GET | 未读消息数 |
| /stat/panorama | GET | 统计全景 |
| /stat/analysis/time | GET | 时间维度分析 |
| /stat/analysis/dept | GET | 部门维度分析 |
| /stat/analysis/amount | GET | 金额维度分析 |
| /stat/export | POST | 统计导出 |
| /common/upload | POST | 文件上传 |

## 7. 约束与限制

- 项目编号（project_code）全局唯一，创建后不可修改
- 投标文件生成需经审核流程，未经审核不可对外提交
- AI解析/检查/分析结果仅供参考，用户确认后方可作为正式数据
- 成本偏差率超过10%自动触发预警，推送待办任务给项目经理
- 风险等级为"高"的预警必须处理后方可关闭
- 知识库引用后自动增加ref_count，确保可追溯
- 模板引用时创建副本（bid_template_copy），不修改原始模板
- AI禁止直连数据库，所有数据操作通过Java后端REST API中转
- 单个文件最大大小：50MB
- AI首次响应时间不超过3秒，流式输出支持实时显示
- 删除操作需二次确认
- 所有Long类型ID字段使用@JsonFormat(shape=STRING)注解
- 所有新增表遵循基础字段规范（is_valid、create_user、create_time、update_user、update_time、tenant_id）
- AI模型调用复用AI对话系统的AiModelService，不重复开发模型调用逻辑
