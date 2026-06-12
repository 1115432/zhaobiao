# AI对话系统 Demo 抽取说明文档

## 一、概述

本 Demo 从资产业务管理平台中抽取 **AI对话系统** 完整功能模块，包含前端、后端、MCP 服务器、数据库 DDL 及设计文档，可独立部署运行。

| 项目 | 说明 |
|------|------|
| 抽取功能 | AI对话系统（多模型对话 / MCP管理 / Skill管理 / Rule管理 / 对话管理） |
| 技术栈 | Vue3 + Vite + Element Plus / Spring Boot 3.2 + MyBatis-Plus / Node.js MCP |
| 抽取日期 | 2026-06-09 |
| 需求ID | 320005625395761152 |

## 二、目录结构

```
demo-AI对话系统/
├── README.md                 # 本说明文档
├── docs/                     # 需求与设计文档
│   ├── [需求文件]AI对话系统.md
│   ├── [概要设计]AI对话系统.md
│   ├── [详细设计]AI对话系统.md
│   ├── [资料]AI对话系统MCP架构[业务].md
│   ├── [流程图]AI对话系统.mmd
│   ├── [时序图]AI对话系统.mmd
│   └── [数据流图]AI对话系统.mmd
├── database/
│   └── schema.sql            # 5张表DDL
├── server/                   # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/ai/chat/
│       ├── controller/       # Chat/Mcp/Skill/Rule 控制器
│       ├── service/          # 业务服务层
│       ├── mapper/           # MyBatis-Plus Mapper
│       ├── entity/           # 实体类（5张表）
│       ├── dto/              # 请求DTO
│       ├── vo/               # 响应VO
│       ├── mcp/              # McpClient/McpManager
│       └── common/           # R/PageVO/异常处理
├── front/                    # Vue3 前端
│   ├── src/views/            # 5个页面视图
│   ├── src/components/       # 10+组件
│   ├── src/api/chatApi.js    # API封装
│   └── package.json
└── mcp-servers/
    └── ai-chat-api/          # 26工具MCP服务器
        ├── index.js
        └── package.json
```

## 三、代码格式

### 3.1 后端（Java）

- **框架**：Spring Boot 3.2.5 + Java 21
- **ORM**：MyBatis-Plus 3.5.5
- **包结构**：`com.ai.chat.{controller|service|mapper|entity|dto|vo|mcp|config|common}`
- **统一响应**：`R<T>` 格式 `{code, msg, data}`
- **分页响应**：`PageVO<T>` 格式 `{records, total, pageNum, pageSize}`
- **主键策略**：雪花算法 VARCHAR(32)
- **逻辑删除**：`is_deleted` 字段

### 3.2 前端（Vue3）

- **框架**：Vue 3.4 + Vite 5.4 + Vue Router 4.3
- **UI库**：Element Plus 2.7
- **目录规范**：
  - `views/` — 页面级组件
  - `components/{chat|mcp|skill|rule|layout|common}/` — 业务组件
  - `api/chatApi.js` — 统一API封装
  - `composables/` — 组合式函数
- **路径别名**：`@` → `src/`

### 3.3 MCP服务器（Node.js）

- **协议**：MCP stdio JSON-RPC
- **SDK**：`@modelcontextprotocol/sdk`
- **工具数**：26个（对应后端全部REST API）
- **数据流**：LLM → McpManager → ai-chat-api MCP → HTTP → Spring Boot API → DB

## 四、DDL（数据库）

数据库名：`ai_chat`，共 5 张表：

| 表名 | 说明 |
|------|------|
| `ai_chat` | AI对话表 |
| `ai_message` | AI消息表 |
| `ai_mcp` | MCP配置表 |
| `ai_skill` | 技能表 |
| `ai_rule` | 规则表 |

完整 DDL 见 `database/schema.sql`，执行前请先创建数据库：

```sql
CREATE DATABASE ai_chat DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE ai_chat;
SOURCE database/schema.sql;
```

## 五、使用说明

### 5.1 环境要求

| 组件 | 版本要求 |
|------|----------|
| JDK | 21+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.0+ |
| LLM API Key | DeepSeek / GLM / Kimi（至少配置一个） |

### 5.2 启动步骤

**步骤1：初始化数据库**

```bash
mysql -u root -p < database/schema.sql
```

**步骤2：配置后端**

编辑 `server/src/main/resources/application.yml`：

- 修改 `spring.datasource.url/username/password` 为本地MySQL连接
- 配置 `llm.models.*.api-key` 为对应模型的API密钥（或通过环境变量 `DEEPSEEK_API_KEY` 等注入）

**步骤3：启动后端**

```bash
cd server
mvn spring-boot:run
# 服务端口：8300
```

**步骤4：安装并启动MCP服务器**

```bash
cd mcp-servers/ai-chat-api
npm install
# 环境变量 API_BASE 默认 http://localhost:8300
node index.js
```

**步骤5：启动前端**

```bash
cd front
npm install
npm run dev
# 访问 http://localhost:5173
```

### 5.3 功能验证

1. **对话**：创建对话 → 选择模型(DeepSeek/GLM/Kimi) → 发送消息 → 查看流式回复
2. **MCP管理**：新增MCP配置 → 重新加载 → 查看在线状态
3. **Skill管理**：创建技能并关联MCP → 启用/禁用
4. **Rule管理**：创建规则 → 调整优先级 → 对话中验证规则生效
5. **对话管理**：查看历史对话 → 重命名/删除

## 六、注意事项

1. **敏感信息已脱敏**：`application.yml` 中的数据库密码、API Key 已替换为占位符，部署前须自行配置
2. **不包含 node_modules**：前端和MCP需分别执行 `npm install`
3. **不包含 Maven target**：后端需执行 `mvn package` 或 `mvn spring-boot:run`
4. **MCP连通性**：MCP服务器需后端(8300)先启动；stdio方式需配置正确的启动命令路径
5. **LLM调用**：至少配置一个模型的 API Key，否则发送消息将失败
6. **无外键约束**：表间关联通过应用层逻辑保证，逻辑删除使用 `is_deleted` 字段
7. **端口冲突**：后端8300、前端5173，如有冲突请修改配置

## 七、抽取来源与范围

### 7.1 抽取来源

| 来源路径 | 说明 |
|----------|------|
| `server/src/` | 后端完整源码（57个Java文件） |
| `download/AI对话系统/front/src/` | 前端完整源码（23个Vue/JS文件） |
| `mcp-servers/ai-chat-api/` | MCP服务器（index.js + package.json） |
| `server/src/main/resources/schema.sql` | 数据库DDL |
| 需求文档库 | 需求/概要/详细设计/MCP架构/流程图等 |

### 7.2 抽取范围

**包含**：
- 5个Controller（Chat/Mcp/Skill/Rule/Message）
- 5个Service及实现类
- 5个Mapper + 5个Entity
- LLM多模型适配（DeepSeek/GLM/Kimi）
- MCP工具调用循环（McpManager/McpClient）
- ai-chat-api MCP（26个工具）
- 5个前端页面 + 10+组件
- SSE流式输出

**不包含**：
- 资产业务管理其他模块代码
- node_modules / Maven target 构建产物
- 测试报告、BUG修复记录（仅文档目录可选保留）
- 真实密码、API Key等敏感配置

### 7.3 关联需求

- 需求名称：AI对话系统
- 需求ID：320005625395761152
- 项目ID：315780782500564992
