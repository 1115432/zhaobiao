# AI智能助手模块 后端接口文档

> 路由前缀：`/ai-assistant`
> Controller：`com.ruoyi.web.controller.project.AiAssistantController`

---

## 一、招标文件解析模块 `/ai-assistant/parse`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/parse/list?projectId=` | 分页，返回TableDataInfo |
| 查询详情 | GET | `/parse/{id}` | 返回AjaxResult |
| 新增（启动解析） | POST | `/parse` | Body: BidParseResult，自动填充createUser |
| 更新 | PUT | `/parse` | Body: BidParseResult，自动填充updateUser |
| 更新解析状态 | PUT | `/parse/{id}/status?parseStatus=` | parseStatus: parsing/parsed/failed |
| 删除（逻辑） | DELETE | `/parse/{id}` | 置isValid=0 |

**BidParseResult 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键（雪花） |
| projectId | Long | 关联项目ID |
| fileUrl | String | 原始文件URL |
| fileName | String | 原始文件名 |
| parseStatus | String | 解析状态：parsing/parsed/failed |
| projectSummary | String | 项目概况（AI提取） |
| qualificationReq | String | 资质要求（JSON） |
| scoringCriteria | String | 评分标准（JSON） |
| technicalParams | String | 技术参数（JSON） |
| commercialTerms | String | 商务条款（JSON） |
| scheduleReq | String | 工期要求（JSON） |
| rawAiResponse | String | AI原始响应 |

---

## 二、投标文件生成模块 `/ai-assistant/generate`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/generate/list?projectId=` | 分页 |
| 查询详情 | GET | `/generate/{id}` | |
| 新增（启动生成） | POST | `/generate` | Body: BidGenerateTask |
| 更新 | PUT | `/generate` | Body: BidGenerateTask |
| 更新生成状态 | PUT | `/generate/{id}/status?generateStatus=` | generateStatus: draft/generating/completed/failed |
| 审核 | PUT | `/generate/{id}/review?reviewStatus=&reviewComment=` | 自动填充reviewerId |
| 删除 | DELETE | `/generate/{id}` | |

**生成编排流程（executeGenerate）：**

1. **大纲规划**：基于解析结果全量字段 + 模板 + RAG检索历史标书结构 → AI规划章节目录
2. **分章节生成**：每章独立RAG检索专业知识 + AI生成章节正文
3. **偏离表生成**：AI逐条比对招标要求与生成内容，提取偏离项
4. **汇总组装**：合并大纲+章节+偏离表，落库并写入版本记录

**BidGenerateTask 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| projectId | Long | 关联项目ID |
| docType | String | 文件类型：technical/business/qualification |
| templateId | Long | 引用模板ID |
| generateStatus | String | 生成状态：draft/generating/completed/failed |
| generatedContent | String | 生成内容（JSON，结构见下方） |
| fileUrl | String | 定稿文件URL |
| versionNo | Integer | 生成版本号 |
| reviewStatus | String | 审核状态：pending/approved/rejected |
| reviewerId | Long | 审核人ID |
| reviewTime | Date | 审核时间 |
| reviewComment | String | 审核意见 |

**generatedContent JSON 结构：**

```json
{
  "templateName": "模板名称",
  "outline": {
    "templateName": "模板名称",
    "chapters": [
      { "title": "章节标题", "keyPoints": ["要点1"], "keywords": "RAG关键词", "estimatedWords": 800, "format": "markdown" }
    ]
  },
  "chapters": [
    { "title": "章节标题", "content": "Markdown正文", "format": "markdown" }
  ],
  "deviationItems": [
    { "requirement": "招标要求条款", "response": "投标响应内容", "deviationType": "完全响应/正偏离/负偏离/未响应", "sourceChapter": "来源章节" }
  ]
}
```

---

## 三、文件智能检查模块 `/ai-assistant/check`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/check/list?projectId=` | 分页 |
| 查询详情 | GET | `/check/{id}` | |
| 新增（启动检查） | POST | `/check` | Body: BidCheckReport |
| 更新 | PUT | `/check` | Body: BidCheckReport |
| 更新检查状态 | PUT | `/check/{id}/status?checkStatus=` | checkStatus: checking/completed/failed |
| 删除 | DELETE | `/check/{id}` | |

**BidCheckReport 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| projectId | Long | 关联项目ID |
| checkType | String | 检查类型：completeness/consistency/compliance/sensitivity |
| totalScore | Integer | 总评分 |
| checkStatus | String | 检查状态：checking/completed/failed |
| checkResult | String | 检查结果（JSON） |
| issueSummary | String | 问题摘要（JSON） |
| fileUrl | String | 检查报告文件URL |

---

## 四、偏离表模块 `/ai-assistant/deviation`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/deviation/list?projectId=&deviationType=` | 分页，deviationType可选 |
| 查询详情 | GET | `/deviation/{id}` | |
| 新增 | POST | `/deviation` | Body: BidDeviationItem |
| 批量新增 | POST | `/deviation/batch` | Body: List\<BidDeviationItem\> |
| 更新 | PUT | `/deviation` | Body: BidDeviationItem |
| 删除 | DELETE | `/deviation/{id}` | |

**BidDeviationItem 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| projectId | Long | 关联项目ID |
| requirementItem | String | 招标要求条款 |
| responseContent | String | 投标响应内容 |
| deviationType | String | 偏离类型：正偏离/负偏离/完全响应/未响应 |
| deviationDesc | String | 偏离说明 |
| clauseSource | String | 条款来源 |

---

## 五、合规审查模块 `/ai-assistant/compliance`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/compliance/list?projectId=&category=&status=` | 分页，category/status可选 |
| 查询详情 | GET | `/compliance/{id}` | |
| 新增 | POST | `/compliance` | Body: BidComplianceItem |
| 批量新增 | POST | `/compliance/batch` | Body: List\<BidComplianceItem\> |
| 更新 | PUT | `/compliance` | Body: BidComplianceItem |
| 删除 | DELETE | `/compliance/{id}` | |

**BidComplianceItem 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| projectId | Long | 关联项目ID |
| category | String | 审查类别：资质合规/文件规范/工期合规/人员合规/报价合规 |
| checkItem | String | 审查项名称 |
| complianceStatus | String | 合规状态：pass/fail/warn |
| complianceDetail | String | 审查详情 |
| clauseReference | String | 条款引用 |

---

## 六、风险预警模块 `/ai-assistant/risk`

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 按项目查询列表 | GET | `/risk/list?projectId=` | 分页 |
| 按条件查询 | GET | `/risk/query?riskType=&riskLevel=&status=` | 分页，参数可选 |
| 查询详情 | GET | `/risk/{id}` | |
| 新增 | POST | `/risk` | Body: BidRiskAlert |
| 更新 | PUT | `/risk` | Body: BidRiskAlert |
| 处理预警 | PUT | `/risk/{id}/handle?status=` | 自动填充handlerId |
| 删除 | DELETE | `/risk/{id}` | |

**BidRiskAlert 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| projectId | Long | 关联项目ID |
| riskType | String | 风险类型：废标风险/合规风险/工期风险/报价风险 |
| riskLevel | String | 风险等级：high/medium/low |
| riskContent | String | 风险描述 |
| clauseSource | String | 条款来源 |
| status | String | 处理状态：pending/processing/resolved/ignored |
| handlerId | Long | 处理人ID |
| handleTime | Date | 处理时间 |
| handleResult | String | 处理结果 |

---

## 数据库表

| 表名 | 说明 |
|------|------|
| bid_parse_result | 标书解析结果 |
| bid_generate_task | 文件生成任务 |
| bid_check_report | 合规检查报告 |
| bid_risk_alert | 风险预警 |
| bid_deviation_item | 偏离表项 |
| bid_compliance_item | 合规审查项 |

所有表共有的审计字段：`is_valid`、`create_user`、`create_time`、`update_user`、`update_time`、`tenant_id`
