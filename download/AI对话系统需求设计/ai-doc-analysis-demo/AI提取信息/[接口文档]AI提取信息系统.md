# [接口文档]AI提取信息系统

## 1. 文件上传

**POST** `/api/upload`

上传.docx文件并解析全文内容。

**请求**：
- Content-Type: multipart/form-data
- 参数: file（.docx文件）

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "docId": 1,
    "fileName": "方案.docx",
    "fileSize": 102400,
    "content": "文档全文内容...",
    "pageCount": 42
  }
}
```

---

## 2. AI文档分析

**POST** `/api/analyze`

对文档内容进行AI结构化分析，提取摘要和关键信息。

**请求**：
```json
{
  "docId": 1,
  "content": "文档全文内容..."
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "summary": "文档摘要",
    "keyInfo": [
      {"id": 1, "category": "项目名称", "value": "智慧园区", "confidence": "高"},
      {"id": 2, "category": "预算金额", "value": "500万元", "confidence": "中"}
    ]
  }
}
```

---

## 3. 多轮对话

**POST** `/api/chat`

与AI进行多轮对话，可选注入文档上下文。

**请求**：
```json
{
  "messages": [
    {"role": "user", "content": "项目预算是多少？"}
  ],
  "docId": 1,
  "apiKey": "sk-xxx",
  "model": "deepseek-chat",
  "temperature": 0.7,
  "maxTokens": 4096
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "apiDelta": [
      {"role": "assistant", "content": "根据文档内容，项目预算为500万元..."}
    ],
    "displayMessages": [
      {"role": "assistant", "content": "根据文档内容，项目预算为500万元..."}
    ],
    "done": true
  }
}
```

---

## 4. 分析结果入库

**POST** `/api/output-db`

将AI提取的关键信息写入doc_analysis_result表。

**请求**：
```json
{
  "docId": 1,
  "results": [
    {"category": "项目名称", "content": "智慧园区", "confidence": "高"},
    {"category": "预算金额", "content": "500万元", "confidence": "中"}
  ]
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "count": 2
  }
}
```

---

## 5. 保存对话记录

**POST** `/api/save-chat`

将对话历史写入chat_history表。

**请求**：
```json
{
  "sessionId": "sess_001",
  "messages": [
    {"role": "user", "content": "项目预算是多少？"},
    {"role": "assistant", "content": "根据文档内容，项目预算为500万元..."}
  ]
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "count": 2
  }
}
```

---

## 6. 业务信息提取入库

**POST** `/api/extract-business`

由AI分析对话内容提取投标业务信息并结构化入库。

**请求**：
```json
{
  "docId": 21,
  "messages": [
    {"role": "user", "content": "..."},
    {"role": "assistant", "content": "..."}
  ]
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "projectId": 1,
    "packageCount": 3
  }
}
```

---

## 7. 项目列表查询

**GET** `/api/projects`

分页查询已入库项目及其包列表。

**请求参数**（query）：

| 参数 | 类型 | 必填 | 说明 |
|--------|--------|------|------|
| page | int | 否 | 页码，从1开始，默认1 |
| size | int | 否 | 每页条数，默认10，上限100 |

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 25,
    "page": 1,
    "size": 10,
    "totalPages": 3,
    "projects": [
      {
        "id": 1,
        "projectName": "智慧园区",
        "budget": "500万",
        "purchaser": "XX局",
        "agent": "XX代理",
        "deadline": "2025-06-01",
        "deposit": "10万",
        "qualification": "...",
        "servicePeriod": "1年",
        "evalMethod": "综合评分法",
        "extData": {},
        "createdAt": "2025-05-01T10:00:00",
        "packages": [
          {
            "id": 1,
            "packageName": "包一",
            "packageBudget": "200万",
            "serviceContent": "...",
            "extData": {}
          }
        ]
      }
    ]
  }
}
```

---

## 通用错误响应

```json
{
  "code": 400,
  "message": "错误描述",
  "data": null
}
```

| 错误码 | 说明 |
|--------|------|
| 400 | 请求参数错误 |
| 500 | 服务器内部错误 |
