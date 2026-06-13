# [TASK-002] 招标文件解析优化升级 - 后端开发任务 [AI生成完成]

## 1. 开发概述

本次后端开发实现了招标文件解析结果从"全量塞ext_data"升级为4张独立结构化表存储，支持来源溯源、多轮追加合并、分类查询展示。

## 2. 开发步骤

### 步骤1：确认4张新表DDL已执行
- 确认数据库ai-demo中bid_basic_info、bid_essential_clause、bid_biz_requirement、bid_score_rule 4张表已存在，DDL与详细设计一致

### 步骤2：创建4个Entity类
- 新建 `BidBasicInfo.java` - 招标基础关键信息实体，含来源溯源字段
- 新建 `BidEssentialClause.java` - 实质性条款实体，含来源章节/页码/原文
- 新建 `BidBizRequirement.java` - 商务资质要求实体，含关联评分项编号
- 新建 `BidScoreRule.java` - 商务评分细则实体，含关联资质/人员/业绩编号

### 步骤3：创建4个DAO接口
- 新建 `BidBasicInfoDao.java` - insert/update/selectByProjectId
- 新建 `BidEssentialClauseDao.java` - batchInsert/selectByProjectId
- 新建 `BidBizRequirementDao.java` - batchInsert/selectByProjectId
- 新建 `BidScoreRuleDao.java` - batchInsert/selectByProjectId

### 步骤4：创建4个DAO实现类
- 新建 `BidBasicInfoDaoImpl.java` - 使用IFNULL实现追加合并更新
- 新建 `BidEssentialClauseDaoImpl.java` - batchUpdate批量插入
- 新建 `BidBizRequirementDaoImpl.java` - batchUpdate批量插入
- 新建 `BidScoreRuleDaoImpl.java` - batchUpdate批量插入

### 步骤5：修改DatabaseService接口
- 新增 `getProjectDetail(Long projectId)` 方法声明

### 步骤6：修改DatabaseServiceImpl
- 注入4个新DAO
- 修改 `extractAndSaveBusiness`：解析AI返回的4类JSON，分别写入4张表
- 修改 `getProjectList`：遍历项目时查询4张表数据
- 新增 `getProjectDetail`：按projectId查询4表详情
- 修改 `BUSINESS_EXTRACT_PROMPT`：从ext_data模式改为4表JSON模式
- 新增4个私有方法：buildBasicInfoMap/buildClauseList/buildBizReqList/buildScoreRuleList

### 步骤7：修改OutputController
- 新增 `GET /api/project-detail/{id}` 接口

### 步骤8：修改ExtractBusinessResponse DTO
- 新增 clauseCount、bizCount、scoreCount 字段

### 步骤9：编译验证
- 执行 `mvn clean install -DskipTests` → BUILD SUCCESS

## 3. 修改记录

### 3.1 数据库

| 操作 | 表名 | 说明 |
|------|------|------|
| 已存在 | bid_basic_info | 招标基础关键信息表（DDL与设计一致） |
| 已存在 | bid_essential_clause | 实质性条款汇总表 |
| 已存在 | bid_biz_requirement | 商务资质人员业绩要求表 |
| 已存在 | bid_score_rule | 商务评分细则关联表 |

### 3.2 新增类

| 类型 | 类名 | 路径 |
|------|------|------|
| Entity | BidBasicInfo | entity/BidBasicInfo.java |
| Entity | BidEssentialClause | entity/BidEssentialClause.java |
| Entity | BidBizRequirement | entity/BidBizRequirement.java |
| Entity | BidScoreRule | entity/BidScoreRule.java |
| Dao | BidBasicInfoDao | dao/BidBasicInfoDao.java |
| Dao | BidEssentialClauseDao | dao/BidEssentialClauseDao.java |
| Dao | BidBizRequirementDao | dao/BidBizRequirementDao.java |
| Dao | BidScoreRuleDao | dao/BidScoreRuleDao.java |
| DaoImpl | BidBasicInfoDaoImpl | dao/impl/BidBasicInfoDaoImpl.java |
| DaoImpl | BidEssentialClauseDaoImpl | dao/impl/BidEssentialClauseDaoImpl.java |
| DaoImpl | BidBizRequirementDaoImpl | dao/impl/BidBizRequirementDaoImpl.java |
| DaoImpl | BidScoreRuleDaoImpl | dao/impl/BidScoreRuleDaoImpl.java |

### 3.3 修改类

| 类型 | 类名 | 修改内容 |
|------|------|----------|
| Service接口 | DatabaseService | 新增getProjectDetail方法声明 |
| ServiceImpl | DatabaseServiceImpl | 注入4个新DAO；修改extractAndSaveBusiness（4表写入）；修改getProjectList（4表查询）；新增getProjectDetail；修改BUSINESS_EXTRACT_PROMPT；新增4个build方法 |
| Controller | OutputController | 新增GET /api/project-detail/{id}接口 |
| DTO | ExtractBusinessResponse | 新增clauseCount/bizCount/scoreCount字段 |

## 4. 核心逻辑说明

### 4.1 多轮追加合并
- bid_basic_info：使用IFNULL更新，非空字段补充，已有数据不覆盖
- bid_essential_clause/bid_biz_requirement/bid_score_rule：追加时batchInsert新增行，不更新已有行

### 4.2 来源溯源
- 每条提取信息标注来源章节、页码、原文片段
- bid_basic_info通过source_*字段标注关键字段来源
- 其余3张表通过source_chapter/source_page/origin_text统一溯源

### 4.3 表间关联
- bid_score_rule通过rel_biz_no/rel_person_no/rel_perf_no关联bid_biz_requirement的req_no
- 4张表通过project_id统一关联同一项目
