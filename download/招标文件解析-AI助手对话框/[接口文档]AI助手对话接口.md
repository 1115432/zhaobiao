# [接口文档]AI助手对话接口

> 路由前缀：`/ai-assistant/chat`  
> Controller：`com.ruoyi.web.controller.project.AiChatController`  
> 鉴权：与 AI 智能助手模块一致，需登录态（Authorization Token）

---

## 一、会话管理

### 1.1 历史会话列表

```
GET /ai-assistant/chat/sessions?projectId={projectId}&keyword={keyword}
```

| 参数 | 必填 | 说明 |
|------|------|------|
| projectId | 是 | 投标项目 ID（字符串） |
| keyword | 否 | 标题关键词模糊搜索 |

**响应示例**

```json
{
  "code": 200,
  "data": [
    {
      "id": "322259427456929792",
      "title": "废标风险分析",
      "modelCode": "deepseek",
      "contextMode": "file",
      "messageCount": 6,
      "updateTime": "2026-06-08 14:30:00"
    }
  ]
}
```

### 1.2 新建会话

```
POST /ai-assistant/chat/sessions
```

**Body**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| projectId | String | 是 | 项目 ID |
| parseResultId | String | 否 | 关联解析文件 ID |
| contextMode | String | 否 | file / global，默认 file |
| modelCode | String | 否 | deepseek / glm / kimi，默认 deepseek |
| title | String | 否 | 标题，默认「新对话」 |

**响应**：`data` 为新会话 ID。

### 1.3 重命名会话

```
PUT /ai-assistant/chat/sessions/{id}
```

**Body**：`{ "title": "新标题" }`

### 1.4 删除会话

```
DELETE /ai-assistant/chat/sessions/{id}
```

逻辑删除会话及全部消息（`is_valid=0`）。

---

## 二、消息查询

```
GET /ai-assistant/chat/sessions/{id}/messages
```

**响应示例**

```json
{
  "code": 200,
  "data": [
    {
      "id": "322259500000000001",
      "role": "user",
      "content": "该文件的废标风险有哪些？",
      "seqNo": 1,
      "createTime": "2026-06-08 14:28:00"
    },
    {
      "id": "322259500000000002",
      "role": "assistant",
      "content": "根据解析结果...",
      "modelCode": "deepseek",
      "ragRefs": [
        {
          "kbName": "历史项目库",
          "sourceFile": "案例.pdf",
          "snippet": "..."
        }
      ],
      "seqNo": 2,
      "createTime": "2026-06-08 14:28:05"
    }
  ]
}
```

---

## 三、流式发送（SSE）

```
POST /ai-assistant/chat/send
Content-Type: application/json
Accept: text/event-stream
```

**Body**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sessionId | String | 否 | 为空则自动创建会话 |
| projectId | String | 是 | 项目 ID |
| parseResultId | String | 条件 | contextMode=file 时必填 |
| contextMode | String | 否 | file / global |
| modelCode | String | 否 | deepseek / glm / kimi |
| content | String | 是 | 用户问题 |

**SSE 事件格式**（每行 `data: {json}`）

| type | 说明 | 字段 |
|------|------|------|
| start | 流开始 | taskId |
| chunk | 文本块 | content |
| done | 完成 | messageId, ragRefs |
| error | 失败 | msg |

**示例**

```
data: {"type":"start","taskId":"322260000000000001"}
data: {"type":"chunk","taskId":"322260000000000001","content":"根据解析结果"}
data: {"type":"done","taskId":"322260000000000001","messageId":"322259500000000002","ragRefs":[]}
```

**业务错误（未解析阻断）**

- contextMode=file 且 parse_status≠parsed 时，SSE 推送 `type=error`，msg=`请先完成文件解析，或切换为全局对话模式`

---

## 四、中止生成

```
POST /ai-assistant/chat/stop
```

**Body**：`{ "taskId": "322260000000000001" }`

中止后已生成部分会作为 assistant 消息持久化。

---

## 五、数据库表

| 表名 | 说明 |
|------|------|
| bid_ai_chat_session | AI 助手会话 |
| bid_ai_chat_message | AI 助手消息 |

DDL：`src/server/sql/ai_chat_ddl.sql`

---

## 六、配置项

```yaml
ai:
  chat:
    deepseek:
      base-url: https://api.deepseek.com
      api-key:        # 为空则 Mock 流式
      model: deepseek-chat
    glm:
      base-url: https://open.bigmodel.cn/api/paas/v4
      api-key:
      model: glm-4-flash
    kimi:
      base-url: https://api.moonshot.cn/v1
      api-key:
      model: moonshot-v1-8k
```

---

*文档版本：v1.0 | 2026-06-08*
