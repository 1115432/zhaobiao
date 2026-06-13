# AI智能助手 - 前后端接口联调文档

## 一、联调概述

本文档记录AI智能助手模块前后端接口联调结果，涵盖6大子模块：招标文件解析、投标文件生成、文件智能检查、偏离表自动生成、合规性审查、风险预警。

- **后端Controller**: `AiAssistantController.java`，路由前缀 `/ai-assistant`
- **前端API文件**: `src/front/src/api/ai-assistant/index.js`
- **前端页面**: `src/front/src/views/ai-assistant/` 下6个子目录

## 二、接口对齐清单

### 2.1 招标文件解析（parse）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| listParseFiles | listParseResult | GET | /ai-assistant/parse/list | projectId(必填) | TableDataInfo{rows,total} | ✅ |
| getParseResult | getParseResult | GET | /ai-assistant/parse/{id} | id(路径) | AjaxResult{data} | ✅ |
| startParse | addParseResult | POST | /ai-assistant/parse | BidParseResult(body) | AjaxResult | ✅ |
| updateParseStatus | updateParseStatus | PUT | /ai-assistant/parse/{id}/status | id(路径),parseStatus(param) | AjaxResult | ✅ |

**字段映射**:
- `parseStatus`: parsing→ing, parsed→ok, failed→fail, 空→wait
- `fileName` → `name`, `createTime` → `date`
- `qualificationReq/scoringCriteria` 等为JSON字符串，前端用`tryParseJson`解析

### 2.2 投标文件生成（generate）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| listParseFiles | listParseResult | GET | /ai-assistant/parse/list | projectId | TableDataInfo | ✅ |
| startGenerate | addGenerateTask | POST | /ai-assistant/generate | BidGenerateTask(body) | AjaxResult | ✅ |
| getGenerateDetail | getGenerateTask | GET | /ai-assistant/generate/{id} | id(路径) | AjaxResult{data} | ✅ |
| updateGenerateTask | editGenerateTask | PUT | /ai-assistant/generate | BidGenerateTask(body) | AjaxResult | ✅ |
| updateGenerateStatus | updateGenerateStatus | PUT | /ai-assistant/generate/{id}/status | id(路径),generateStatus(param) | AjaxResult | ✅ |

**字段映射**:
- `generateStatus`: generating→生成中, generated→已生成, failed→失败
- `generatedContent` 为JSON字符串，前端解析为sections数组+sectionContents映射
- 项目列表从parse模块获取，前端过滤parseStatus=parsed

**轮询机制**: 启动生成后每3秒轮询`getGenerateDetail`，检查generateStatus直到generated/failed，最多30次(90秒)

### 2.3 文件智能检查（check）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| getCheckResult | getCheckReport | GET | /ai-assistant/check/{id} | id(路径) | AjaxResult{data} | ✅ |
| startCheck | addCheckReport | POST | /ai-assistant/check | BidCheckReport(body) | AjaxResult | ✅ |
| updateCheckStatus | editCheckReport | PUT | /ai-assistant/check | {id,checkStatus}(body) | AjaxResult | ✅ |

**字段映射**:
- `checkStatus`: checking→检查中, checked→已完成, failed→失败
- `checkResult` 为JSON字符串，解析为dimensions/issues/history
- `totalScore/errorCount/warnCount/okCount` 直接映射

**注意**: 后端无`/check/{id}/status`接口，状态更新通过`PUT /check`传body实现

### 2.4 偏离表自动生成（deviation）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| getDeviationTable | listDeviationItem | GET | /ai-assistant/deviation/list | projectId(必填),deviationType(可选) | TableDataInfo | ✅ |
| addDeviationItem | addDeviationItem | POST | /ai-assistant/deviation | BidDeviationItem(body) | AjaxResult | ✅ |
| updateDeviationItem | editDeviationItem | PUT | /ai-assistant/deviation | BidDeviationItem(body) | AjaxResult | ✅ |

**字段映射**:
- `deviationType`: 完全响应/正偏离/负偏离/未响应
- `requirementText` → `requirement`, `responseText` → `response`
- `deviationContent` 为JSON字符串，解析为items数组

### 2.5 合规性审查（compliance）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| getComplianceResult | listComplianceItem | GET | /ai-assistant/compliance/list | projectId(必填),category,status(可选) | TableDataInfo | ✅ |
| startCompliance | addComplianceItem | POST | /ai-assistant/compliance | BidComplianceItem(body) | AjaxResult | ✅ |
| updateComplianceStatus | editComplianceItem | PUT | /ai-assistant/compliance | {id,complianceStatus}(body) | AjaxResult | ✅ |

**字段映射**:
- `complianceStatus`: checking→审查中, checked→已完成, failed→失败
- `complianceContent` 为JSON字符串，解析为items数组
- `checkItem` → `name`, `checkDetail` → `detail`, `checkCategory` → `category`

**轮询机制**: 启动审查后每3秒轮询，检查complianceStatus直到checked/failed，最多90秒

**注意**: 后端无`/compliance/{id}/status`接口，状态更新通过`PUT /compliance`传body实现

### 2.6 风险预警（risk）

| 前端函数 | 后端接口 | 方法 | URL | 入参 | 出参 | 状态 |
|---------|---------|------|-----|------|------|------|
| listRisks | listRiskAlert | GET | /ai-assistant/risk/list | projectId(必填) | TableDataInfo | ✅ |
| queryRisks | queryRiskAlert | GET | /ai-assistant/risk/query | riskType,riskLevel,status(可选) | TableDataInfo | ✅ |
| updateRiskStatus | handleRiskAlert | PUT | /ai-assistant/risk/{id}/handle | id(路径),status(param) | AjaxResult | ✅ |

**字段映射**:
- `riskLevel`: high/med/low → 前端等级标签
- `riskContent` → `content`, `riskSource` → `source`
- `handleStatus`: unhandled/handled

**注意**: 无projectId时使用`queryRisks`（支持可选参数），有projectId时使用`listRisks`

## 三、已修复问题

| 问题 | 严重程度 | 修复方案 |
|------|---------|---------|
| 前端`updateCheckStatus`调用不存在的`/check/{id}/status` | High | 改为`PUT /check`传body |
| 前端`updateComplianceStatus`调用不存在的`/compliance/{id}/status` | High | 改为`PUT /compliance`传body |
| 前端`updateRiskStatus`调用不存在的`/risk/{id}/status` | High | 改为`/risk/{id}/handle`传params |
| `loadProjects`传`parseStatus=parsed`但后端不支持此参数 | Medium | 改为获取全部后前端过滤 |
| `handleCheck`启动审查后立即获取结果（异步未完成） | Medium | 改为轮询模式等待完成 |
| `listRisks`不传projectId导致后端400 | Medium | 无projectId时使用queryRisks |

## 四、编译验证

- 前端编译：`npm run build:prod` ✅ 通过，无错误
- 修改文件：6个Vue页面 + 1个API文件
- Mock数据：已全部移除（projectList/sectionContents/checkResult等硬编码数据）

## 五、代码规范

- 中文注释覆盖率约30%，关键方法和字段映射均有注释
- 变量名与后端字段保持一致映射关系
- 所有JSON字符串字段使用`tryParseJson`安全解析
- 异步操作使用`async/await`，轮询使用`setInterval`+超时清理
