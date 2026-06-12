# [TASK-001] 招标文件解析优化升级 - 数据库任务 [AI生成完成]

## 1. 任务概述

新增4张独立结构化表，支持招标文件解析结果的分类存储、来源溯源和多轮合并。

## 2. 数据库变更记录

| 序号 | 表名 | 操作类型 | 说明 |
|------|------|----------|------|
| 1 | bid_basic_info | 新建 | 招标基础关键信息表 |
| 2 | bid_essential_clause | 新建 | 实质性条款汇总表 |
| 3 | bid_biz_requirement | 新建 | 商务资质人员业绩要求表 |
| 4 | bid_score_rule | 新建 | 商务评分细则关联表 |

## 3. 各表结构详情

### 3.1 bid_basic_info（招标基础关键信息表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 基础信息ID，自增主键 |
| project_id | bigint | 是 | 项目ID |
| project_name | varchar(500) | 否 | 项目名称 |
| purchaser | varchar(200) | 否 | 采购人 |
| agent | varchar(200) | 否 | 采购代理机构 |
| signup_time | varchar(200) | 否 | 报名时间 |
| open_time | varchar(200) | 否 | 开标时间 |
| budget | varchar(200) | 否 | 预算金额 |
| period | varchar(500) | 否 | 合同期限 |
| pay_method | text | 否 | 付款方式 |
| project_scope | text | 否 | 项目概况 |
| source_project_name | varchar(200) | 否 | 来源-项目名称 |
| source_budget | varchar(200) | 否 | 来源-预算金额 |
| source_pay_method | varchar(200) | 否 | 来源-付款方式 |
| created_at | datetime | 是 | 创建时间，默认CURRENT_TIMESTAMP |

**索引**: `idx_project_id` (project_id)

**来源溯源字段说明**: `source_*` 字段记录原始提取值，用于多轮合并时对比溯源。

### 3.2 bid_essential_clause（实质性条款汇总表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 条款ID，自增主键 |
| project_id | bigint | 是 | 项目ID |
| clause_no | varchar(32) | 否 | 条款编号 |
| clause_type | varchar(32) | 否 | 条款类型(否决性/硬性约束/实质性响应) |
| clause_content | text | 否 | 条款内容 |
| require_content | text | 否 | 响应要求 |
| source_chapter | varchar(200) | 否 | 来源章节 |
| source_page | varchar(32) | 否 | 来源页码 |
| origin_text | text | 否 | 原文片段 |
| created_at | datetime | 是 | 创建时间 |

**索引**: `idx_project_id` (project_id)

### 3.3 bid_biz_requirement（商务资质人员业绩要求表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 要求ID，自增主键 |
| project_id | bigint | 是 | 项目ID |
| req_no | varchar(32) | 否 | 要求编号 |
| req_category | varchar(32) | 否 | 要求类别(企业资质/人员资质/业绩/财务/商务限制) |
| req_content | text | 否 | 具体要求 |
| level_desc | varchar(200) | 否 | 资质等级 |
| rel_score_no | varchar(32) | 否 | 关联评分项编号 |
| source_chapter | varchar(200) | 否 | 来源章节 |
| source_page | varchar(32) | 否 | 来源页码 |
| origin_text | text | 否 | 原文片段 |
| created_at | datetime | 是 | 创建时间 |

**索引**: `idx_project_id` (project_id)

**关联说明**: `rel_score_no` 字段关联 `bid_score_rule.score_no`，实现资质要求与评分项的软关联（无外键约束）。

### 3.4 bid_score_rule（商务评分细则关联表）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | bigint | 是 | 评分项ID，自增主键 |
| project_id | bigint | 是 | 项目ID |
| score_no | varchar(32) | 否 | 评分项编号 |
| score_factor | varchar(200) | 否 | 评分因素 |
| score_content | text | 否 | 评分内容 |
| score_value | int | 否 | 分值 |
| rel_biz_no | varchar(200) | 否 | 关联资质要求编号 |
| rel_person_no | varchar(200) | 否 | 关联人员要求编号 |
| rel_perf_no | varchar(200) | 否 | 关联业绩要求编号 |
| source_chapter | varchar(200) | 否 | 来源章节 |
| source_page | varchar(32) | 否 | 来源页码 |
| origin_text | text | 否 | 原文片段 |
| created_at | datetime | 是 | 创建时间 |

**索引**: `idx_project_id` (project_id)

**关联说明**: `rel_biz_no`/`rel_person_no`/`rel_perf_no` 字段关联 `bid_biz_requirement.req_no`，实现评分项与资质/人员/业绩要求的软关联（无外键约束）。

## 4. 索引策略

4张表均建立 `idx_project_id` 索引，与现有 `bid_package`、`bid_project` 表保持一致，支持按项目ID高效查询。

## 5. 设计说明

### 5.1 与现有表的关系

- 4张新表通过 `project_id` 与现有 `bid_project` 表关联（软关联，无外键约束）
- 表结构与现有 `bid_package`/`bid_project` 保持一致的设计风格（AUTO_INCREMENT主键、created_at时间戳、utf8mb4字符集）

### 5.2 来源溯源设计

- `bid_basic_info` 表的 `source_*` 字段记录原始提取值，用于多轮合并时对比
- 其余3张表的 `source_chapter`/`source_page`/`origin_text` 字段记录提取来源

### 5.3 关联设计

- 表间通过编号字段（`rel_score_no`、`rel_biz_no`等）实现软关联
- 不使用外键约束，符合项目规范

## 6. DDL文件

详见: `[TASK-001]招标文件解析优化升级-DDL.sql`
