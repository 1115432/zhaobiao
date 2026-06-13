# [TASK-002] 招标文件解析优化升级 - 后端开发任务

## 1. 要做什么？

新增4个Entity类、4个DAO接口及实现、修改Service层和Controller层，实现招标文件解析结果的4表结构化存储和查询。

## 2. 有哪些类？

### 2.1 Entity层（新增）

| 类名 | 路径 | 作用 |
|------|------|------|
| BidBasicInfo | entity/ | 招标基础关键信息实体，对应bid_basic_info表 |
| BidEssentialClause | entity/ | 实质性条款实体，对应bid_essential_clause表 |
| BidBizRequirement | entity/ | 商务资质要求实体，对应bid_biz_requirement表 |
| BidScoreRule | entity/ | 商务评分细则实体，对应bid_score_rule表 |

### 2.2 DAO层（新增）

| 类名 | 路径 | 作用 |
|------|------|------|
| BidBasicInfoDao | dao/ | 基础信息DAO接口 |
| BidBasicInfoDaoImpl | dao/impl/ | 基础信息DAO实现 |
| BidEssentialClauseDao | dao/ | 实质性条款DAO接口 |
| BidEssentialClauseDaoImpl | dao/impl/ | 实质性条款DAO实现 |
| BidBizRequirementDao | dao/ | 商务资质要求DAO接口 |
| BidBizRequirementDaoImpl | dao/impl/ | 商务资质要求DAO实现 |
| BidScoreRuleDao | dao/ | 评分细则DAO接口 |
| BidScoreRuleDaoImpl | dao/impl/ | 评分细则DAO实现 |

### 2.3 Service层（修改）

| 类名 | 路径 | 作用 |
|------|------|------|
| DatabaseService | service/ | 接口：新增getProjectDetail方法声明 |
| DatabaseServiceImpl | service/impl/ | 实现：修改extractAndSaveBusiness、getProjectList，新增getProjectDetail |

### 2.4 Controller层（修改）

| 类名 | 路径 | 作用 |
|------|------|------|
| OutputController | controller/ | 新增project-detail接口 |

### 2.5 DTO层（修改）

| 类名 | 路径 | 作用 |
|------|------|------|
| ExtractBusinessResponse | dto/ | 新增clauseCount、bizCount、scoreCount字段 |

## 3. 每个的作用是什么？

### 3.1 DAO接口方法

| DAO接口 | 方法 | 作用 |
|---------|------|------|
| BidBasicInfoDao | insert(BidBasicInfo) | 插入基础信息 |
| BidBasicInfoDao | update(BidBasicInfo) | 更新基础信息（追加合并用） |
| BidBasicInfoDao | selectByProjectId(Long) | 按项目ID查询基础信息 |
| BidEssentialClauseDao | batchInsert(List) | 批量插入条款 |
| BidEssentialClauseDao | selectByProjectId(Long) | 按项目ID查询条款列表 |
| BidBizRequirementDao | batchInsert(List) | 批量插入商务要求 |
| BidBizRequirementDao | selectByProjectId(Long) | 按项目ID查询要求列表 |
| BidScoreRuleDao | batchInsert(List) | 批量插入评分项 |
| BidScoreRuleDao | selectByProjectId(Long) | 按项目ID查询评分列表 |

### 3.2 Service层修改

**DatabaseServiceImpl - extractAndSaveBusiness方法修改**：
- 构建结构化提取Prompt：从ext_data模式改为4表JSON模式
- 解析AI返回的4类JSON：basicInfo/essentialClauses/bizRequirements/scoreRules
- 新增写入bid_basic_info（insert或update）
- 新增批量写入bid_essential_clause
- 新增批量写入bid_biz_requirement
- 新增批量写入bid_score_rule
- 响应新增4表写入条数

**DatabaseServiceImpl - getProjectList方法修改**：
- 遍历项目时查询4张表数据
- 每个项目新增basicInfo/clauses/bizRequirements/scoreRules字段

**DatabaseServiceImpl - 新增getProjectDetail方法**：
- 按projectId查询bid_basic_info
- 按projectId查询bid_essential_clause列表
- 按projectId查询bid_biz_requirement列表
- 按projectId查询bid_score_rule列表
- 组装Map返回

**DatabaseServiceImpl - BUSINESS_EXTRACT_PROMPT常量修改**：
- 从"输出project+packages JSON"改为"输出4类JSON"
- basicInfo对象：项目名称、采购人、代理机构、报名时间、开标时间、预算金额、合同期限、付款方式、项目概况、来源标注
- essentialClauses数组：条款编号、类型、内容、响应要求、来源章节/页码/原文
- bizRequirements数组：要求编号、类别、具体要求、资质等级、关联评分项、来源章节/页码/原文
- scoreRules数组：评分项编号、评分因素、评分内容、分值、关联资质/人员/业绩编号、来源章节/页码/原文

### 3.3 Controller层修改

**OutputController - 新增接口**：

| 方法 | 路径 | 作用 |
|------|------|------|
| getProjectDetail | GET /api/project-detail/{id} | 查询项目4表详情 |

### 3.4 DTO层修改

**ExtractBusinessResponse**：新增字段 clauseCount、bizCount、scoreCount
