# [接口文档]AI智能助手编排接口

> 路由前缀：`/ai-assistant`  
> Controller：`com.ruoyi.web.controller.project.AiAssistantController`  
> 编排服务：`com.ruoyi.system.service.impl.AiAssistantOrchestratorServiceImpl`

---

## 一、新增编排接口

### 1.1 触发招标文件解析

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| 路径 | `/ai-assistant/parse/{id}/execute` |
| 说明 | 启动 AI 解析：RAG 检索 → 结构化提取 → 批量写风险/合规 → 更新 parse_status |

**路径参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | Long | 解析记录 ID |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": "321837256846823424",
    "parseStatus": "parsed",
    "projectSummary": "项目名称：...",
    "bidDecision": "pending"
  }
}
```

**状态流转**：`parsing` → `parsed` / `failed`

**防重复**：当前状态为 `parsing` 时返回错误

---

### 1.2 参标决策

| 项目 | 内容 |
|------|------|
| 方法 | PUT |
| 路径 | `/ai-assistant/parse/{id}/decision` |
| 说明 | 记录参标决策并回写项目状态 |

**请求体**

```json
{
  "decision": "abandon",
  "reason": "预算不足"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| decision | String | 是 | `bid` 决定参标 / `abandon` 放弃参标 |
| reason | String | 否 | 放弃原因（abandon 时建议填写） |

**业务规则**

- 须先完成解析（`parse_status=parsed`）
- `abandon` → 项目状态变更为「已放弃」
- `bid` → 更新 `bid_decision=bid`，项目保持进行中

---

### 1.3 触发投标文件生成

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| 路径 | `/ai-assistant/generate/{id}/execute` |
| 说明 | AI 生成草稿、偏离表、版本留存 |

**请求体（可选）**

```json
{
  "templateId": "318945245290516480",
  "parseResultId": "321837256846823424"
}
```

**前置校验**：关联解析记录状态须为 `parsed`

**状态流转**：`generating` → `completed` / `failed`

---

### 1.4 模板推荐

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| 路径 | `/ai-assistant/generate/recommend?parseResultId={id}` |
| 说明 | 按解析结果从模板库推荐适用模板（最多 5 条） |

---

### 1.5 偏离表导出

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| 路径 | `/ai-assistant/generate/{id}/deviation/export?format=excel` |
| 说明 | 导出 CSV 格式偏离表 |

**Query 参数**

| 参数 | 默认值 | 说明 |
|------|--------|------|
| format | excel | excel/xlsx/word（当前均输出 CSV） |

---

### 1.6 触发智能检查

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| 路径 | `/ai-assistant/check/{id}/execute` |
| 说明 | 六维 AI 检查 → 综合评分 → 问题列表 → 合规项 |

**请求体（可选）**

```json
{
  "parseResultId": "xxx",
  "generateTaskId": "yyy",
  "bidFileUrl": "/uploads/bid_v1.4.docx"
}
```

**check_detail JSON 结构**

| 节点 | 说明 |
|------|------|
| dimensions | 六维评分数组：code/name/score/status/issueCount |
| issues | 问题列表：severity/dim/desc/location/suggestion |
| coverage | 评分点覆盖：name/status |
| totalScore | 综合评分 0-100 |

---

### 1.7 导出检查报告

| 项目 | 内容 |
|------|------|
| 方法 | GET |
| 路径 | `/ai-assistant/check/{id}/export?format=pdf` |
| 说明 | 导出检查报告文本摘要 |

---

### 1.8 提交检查报告审批

| 项目 | 内容 |
|------|------|
| 方法 | POST |
| 路径 | `/ai-assistant/check/{id}/submit-approval` |
| 说明 | 调用协同审批模块发起审批流程 |

**前置条件**

- 检查状态为 `completed`
- 无未修复高危问题（`high_issue_count=0`）

**响应示例**

```json
{
  "code": 200,
  "data": {
    "flowNo": "SP-2026-001",
    "flowId": "123456789"
  }
}
```

---

## 二、数据库增量字段

执行脚本：`src/server/sql/ai_assistant_alter_ddl.sql`

| 表 | 新增字段 |
|----|----------|
| bid_parse_result | bid_decision, abandon_reason, rag_context |
| bid_generate_task | parse_result_id, version_no |
| bid_check_report | generate_task_id, total_score, high/medium/low_issue_count |
| bid_risk_alert | parse_result_id |
| bid_compliance_item | parse_result_id |

---

## 三、新增服务类

| 类 | 路径 | 职责 |
|----|------|------|
| IAiAssistantOrchestratorService | service/ | 编排接口 |
| AiAssistantOrchestratorServiceImpl | service/impl/ | 解析/生成/检查/决策闭环 |
| IAiExternalClient | service/ | 外部 AI 调用抽象 |
| AiExternalClientImpl | service/impl/ | Mock AI 实现（可替换真实 endpoint） |
| IAiRagContextService | service/ | RAG 上下文检索 |
| AiRagContextServiceImpl | service/impl/ | 基于知识库关键词检索 |

---

*文档版本：v1.0 | 创建日期：2026-06-07*
