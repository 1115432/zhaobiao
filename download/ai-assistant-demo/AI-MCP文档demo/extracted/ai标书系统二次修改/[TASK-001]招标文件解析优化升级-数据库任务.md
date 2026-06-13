# [TASK-001] 招标文件解析优化升级 - 数据库任务

## 1. 要做什么？

新增4张独立结构化表，支持招标文件解析结果的分类存储、来源溯源和多轮合并。

## 2. 有哪些表？

| 表名 | 说明 |
|------|------|
| bid_basic_info | 招标基础关键信息表 |
| bid_essential_clause | 实质性条款汇总表 |
| bid_biz_requirement | 商务资质人员业绩要求表 |
| bid_score_rule | 商务评分细则关联表 |

## 3. DDL

```sql
CREATE TABLE `bid_basic_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '基础信息ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `project_name` varchar(500) DEFAULT NULL COMMENT '项目名称',
  `purchaser` varchar(200) DEFAULT NULL COMMENT '采购人',
  `agent` varchar(200) DEFAULT NULL COMMENT '采购代理机构',
  `signup_time` varchar(200) DEFAULT NULL COMMENT '报名时间',
  `open_time` varchar(200) DEFAULT NULL COMMENT '开标时间',
  `budget` varchar(200) DEFAULT NULL COMMENT '预算金额',
  `period` varchar(500) DEFAULT NULL COMMENT '合同期限',
  `pay_method` text DEFAULT NULL COMMENT '付款方式',
  `project_scope` text DEFAULT NULL COMMENT '项目概况',
  `source_project_name` varchar(200) DEFAULT NULL COMMENT '来源-项目名称',
  `source_budget` varchar(200) DEFAULT NULL COMMENT '来源-预算金额',
  `source_pay_method` varchar(200) DEFAULT NULL COMMENT '来源-付款方式',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='招标基础关键信息表';

CREATE TABLE `bid_essential_clause` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '条款ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `clause_no` varchar(32) DEFAULT NULL COMMENT '条款编号',
  `clause_type` varchar(32) DEFAULT NULL COMMENT '条款类型(否决性/硬性约束/实质性响应)',
  `clause_content` text DEFAULT NULL COMMENT '条款内容',
  `require_content` text DEFAULT NULL COMMENT '响应要求',
  `source_chapter` varchar(200) DEFAULT NULL COMMENT '来源章节',
  `source_page` varchar(32) DEFAULT NULL COMMENT '来源页码',
  `origin_text` text DEFAULT NULL COMMENT '原文片段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='实质性条款汇总表';

CREATE TABLE `bid_biz_requirement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '要求ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `req_no` varchar(32) DEFAULT NULL COMMENT '要求编号',
  `req_category` varchar(32) DEFAULT NULL COMMENT '要求类别(企业资质/人员资质/业绩/财务/商务限制)',
  `req_content` text DEFAULT NULL COMMENT '具体要求',
  `level_desc` varchar(200) DEFAULT NULL COMMENT '资质等级',
  `rel_score_no` varchar(32) DEFAULT NULL COMMENT '关联评分项编号',
  `source_chapter` varchar(200) DEFAULT NULL COMMENT '来源章节',
  `source_page` varchar(32) DEFAULT NULL COMMENT '来源页码',
  `origin_text` text DEFAULT NULL COMMENT '原文片段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商务资质人员业绩要求表';

CREATE TABLE `bid_score_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评分项ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `score_no` varchar(32) DEFAULT NULL COMMENT '评分项编号',
  `score_factor` varchar(200) DEFAULT NULL COMMENT '评分因素',
  `score_content` text DEFAULT NULL COMMENT '评分内容',
  `score_value` int DEFAULT NULL COMMENT '分值',
  `rel_biz_no` varchar(200) DEFAULT NULL COMMENT '关联资质要求编号',
  `rel_person_no` varchar(200) DEFAULT NULL COMMENT '关联人员要求编号',
  `rel_perf_no` varchar(200) DEFAULT NULL COMMENT '关联业绩要求编号',
  `source_chapter` varchar(200) DEFAULT NULL COMMENT '来源章节',
  `source_page` varchar(32) DEFAULT NULL COMMENT '来源页码',
  `origin_text` text DEFAULT NULL COMMENT '原文片段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商务评分细则关联表';
```

## 4. 索引

4张表均建立 `idx_project_id` 索引，与现有 `bid_package` 表一致。

## 5. 初始化数据

无需初始化数据。
