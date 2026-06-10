# AI智能助手-子 数据库开发文档

## 一、任务概述

| 项目 | 内容 |
|------|------|
| 需求ID | 321585411045937152 |
| 任务编号 | TASK-001 |
| 模块名称 | AI智能助手-子 |
| 开发类型 | 数据库开发（增量DDL） |
| 数据库 | ry-vue |
| 执行状态 | ✅ AI生成完成 |

## 二、数据库变更清单

| 序号 | 表名 | 说明 | 操作类型 |
|------|------|------|---------|
| 1 | bid_parse_result | 标书解析结果表 | 修改（新增3字段） |
| 2 | bid_generate_task | 文件生成任务表 | 修改（新增2字段+1索引） |
| 3 | bid_check_report | 合规检查报告表 | 修改（新增5字段+1索引） |
| 4 | bid_risk_alert | 风险预警表 | 修改（新增1字段+1索引） |
| 5 | bid_compliance_item | 合规审查项表 | 修改（新增1字段） |

## 三、新增字段详情

### 3.1 bid_parse_result

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| bid_decision | varchar(20) | 否 | pending | 参标决策（pending/bid/abandon） |
| abandon_reason | varchar(500) | 否 | NULL | 放弃参标原因 |
| rag_context | text | 否 | NULL | RAG检索上下文JSON |

### 3.2 bid_generate_task

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| parse_result_id | bigint | 否 | NULL | 关联解析结果ID |
| version_no | int | 否 | 1 | 生成版本号 |

索引：idx_parse_result_id(parse_result_id)

### 3.3 bid_check_report

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| generate_task_id | bigint | 否 | NULL | 被检查的生成任务ID |
| total_score | int | 否 | NULL | 综合评分0-100 |
| high_issue_count | int | 否 | 0 | 高危问题数 |
| medium_issue_count | int | 否 | 0 | 中级警告数 |
| low_issue_count | int | 否 | 0 | 低级提示数 |

索引：idx_generate_task_id(generate_task_id)

### 3.4 bid_risk_alert

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| parse_result_id | bigint | 否 | NULL | 关联解析结果ID |

索引：idx_parse_result_id(parse_result_id)

### 3.5 bid_compliance_item

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| parse_result_id | bigint | 否 | NULL | 关联解析结果ID（解析阶段） |

## 四、check_detail JSON 结构约定

存于 bid_check_report.check_detail，不另建表：

| 节点 | 说明 |
|------|------|
| dimensions | 六维评分数组：code/name/score/status/issueCount |
| issues | 问题列表：severity/dim/desc/location/requirement/suggestion |
| coverage | 评分点覆盖：name/score/status |
| historyCompare | 历次检查对比摘要（可选） |

## 五、数据库变更DDL文件

| 文件名 | 说明 |
|--------|------|
| `[TASK-001]AI智能助手-子-DDL.sql` | 本次增量DDL脚本（ry-vue库） |

## 六、执行记录

| 序号 | 操作 | 表名 | 执行结果 |
|------|------|------|---------|
| 1 | ALTER TABLE | bid_parse_result | ✅ 成功（+bid_decision/abandon_reason/rag_context） |
| 2 | ALTER TABLE | bid_generate_task | ✅ 成功（+parse_result_id/version_no/idx_parse_result_id） |
| 3 | ALTER TABLE | bid_check_report | ✅ 成功（+generate_task_id/total_score/high/medium/low_issue_count/idx_generate_task_id） |
| 4 | ALTER TABLE | bid_risk_alert | ✅ 成功（+parse_result_id/idx_parse_result_id） |
| 5 | ALTER TABLE | bid_compliance_item | ✅ 成功（+parse_result_id） |

## 七、约束说明

- 所有变更均未使用外键约束（遵循项目规范）
- 子表通过 project_id、parse_result_id、generate_task_id 等字段逻辑关联
- bid_decision 默认值 pending，无需额外初始化数据
- Entity/Mapper 同步由后端开发任务（TASK-002）负责

## 八、状态枚举参考

| 域 | 字段 | 取值 |
|----|------|------|
| 解析 | parse_status | parsing / parsed / failed |
| 生成 | generate_status | draft / generating / completed / failed |
| 检查 | check_status | checking / completed / failed |
| 参标 | bid_decision | pending / bid / abandon |
| 风险 | risk_level | high / medium / low |
| 风险处理 | status | pending / resolved / ignored |
