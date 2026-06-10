---

name: singulo-agent-manager

description: Singulo项目MCP操作规则。包括文件上传/下载、需求文件获取、get_file_by_rag 知识库向量检索、步骤创建（create_step / create_step_by_id）/更新、提示词内容获取、测试历史上传、Demo库管理（列表/详情/下载/搜索/评分/save_demo上传个人zip，均经process_mcp_request之demo类型）、报价模块（get_module_types拉取模块类型字典、submit_quote提交报价）等MCP调用规范。当用户提到需求ID、需求名、文件序号、RAG检索、创建步骤、按提示词ID挂接步骤、修改步骤、下载文件、上传测试记录、demo库、demo列表、demo详情、demo下载、demo搜索、demo评分、save_demo、报价、模块类型字典、submit_quote、get_module_types、Soken等操作时激活此技能。

---

# Singulo MCP 操作规则

项目ID（project_id）: `{project_id}`

**约定**：通过 `process_mcp_request` 且 **`mcp_type: step`** 时（如 **`create_step`**、**`create_step_by_id`**），**`params.project_id` 必须传入**（字符串），与后端 `projectId` 一致，**不可省略**；插件与后端会做项目与父步骤一致性校验。

## 1. 保存文件到文档（save_file）

**`save_file` 为 MCP 顶层工具**，直接调用工具 `save_file`，参数**扁平传递**（不要包在 `mcp_type` / `action` / `params` 里）。

> 旧版通过 `process_mcp_request` 传入 `action: save_file` 的方式**已废弃**，请勿再使用。

**参数说明（与插件 `agent-manager` 一致）**

| 参数 | 说明 |
|------|------|
| `file_path` | **必填**，本地文件绝对路径 |
| `project_id` | 资料 / 微调BUG / 文档类型类上传时通常必填 |
| `id` | 按文件类型：步骤文件=需求ID；产品文件=需求ID（必填）；资料=categoryId（可选）；微调BUG=bugId；文档类型=docTypeId |
| `requirement_id` | 可选，与 `id` 等价，传入后会映射为 `id` |
| `description` | 可选，描述 |
| `product_file_type` | 可选，产品文件类型（如需求文件、需求原型、详细设计等） |
| `priority` | 可选，仅 `[资料]` 类有效：0=低，1=中，2=高 |

**按文件名前缀自动路由**（详见插件工具描述）：`[TASK-XXX]` 步骤文件、`[资料]` 系统库、`[微调BUG]` BUG 附件、`[整体]` 文档类型、**其他文件名**则按需求产品文件保存。产品文件须提供 `id`（需求ID），**不支持**按 `name` 保存（`name` 已废弃）。

### 上传 [资料] 技能库

> 上传 `[资料]` 类文档到技能库时，`id`（categoryId）存在则填写，不存在可省略。

```json
{
  "file_path": "d:/code/code-assistant-1/download/[资料]接口文档模版.md",
  "project_id": "{project_id}",
  "id": "{categoryId，可选}",
  "description": "*********",
  "priority": 1
}
```

### 按需求 ID 保存产品文件

```json
{
  "file_path": "d:/code/code-assistant-1/download/需求文档.md",
  "id": "{需求ID}",
  "project_id": "{project_id}",
  "description": "xxx",
  "product_file_type": "需求文件"
}
```

### 上传步骤文件（文件名以 [TASK-XXX] 开头）

```json
{
  "file_path": "d:/code/code-assistant-1/download/[TASK-001]实现用户登录.md",
  "id": "{需求ID}",
  "project_id": "{project_id}",
  "description": "步骤实现文档"
}
```

## 2. 获取文件（get_files）

通过 McpFactory 的 `process_mcp_request` 调用 `get_files`。

### 按需求ID获取

```json
{
  "action": "get_files",
  "mcp_type": "file",
  "params": {
    "requirement_id": "{需求ID}",
    "product_file_type": "[需求文件/流程图/时序图/详细设计，按文本内容选填]",
    "task_key": "[TASK-XXX，按文本内容选填]"
  }
}
```

### 按需求名获取

```json
{
  "action": "get_files",
  "mcp_type": "file",
  "params": {
    "name": "{需求名字}",
    "project_id": "{project_id}",
    "product_file_type": "[需求文件/流程图/时序图/详细设计，按文本内容选填]",
    "task_key": "[TASK-XXX，按文本内容选填]"
  }
}
```

### 按系统库资料名获取

> 当文件名以 `[资料]` 开头时，使用此方式获取。

```json
{
  "action": "get_files",
  "mcp_type": "file",
  "params": {
    "name": "{完整文件名，如 [资料]接口文档模版.md}",
    "project_id": "{project_id}"
  }
}
```

## 3. 按文件序号访问文件（get_file_by_id）

当用户命令为"我访问 文件序号 = *****"时使用。

### 方式一（推荐，自动识别文本中的文件序号）

```json
{
  "mcp_type": "file",
  "action": "get_file_by_id",
  "params": {
    "text": "文件序号 = {文件ID}"
  }
}
```

### 方式二（直接传入文件ID）

```json
{
  "mcp_type": "file",
  "action": "get_file_by_id",
  "params": {
    "file_id": "{文件ID}"
  }
}
```

> 注意：文件ID必须是字符串类型，避免Long精度丢失问题。

## 4. 知识库向量检索（get_file_by_rag）

通过 `process_mcp_request`，`mcp_type: file`，`action: get_file_by_rag`。

**作用**：对 RAG 知识库做**向量检索**，按关键词返回 **`fileIds`（字符串列表）** 及 `items`（`fileId`、`kbId`、`score` 等）。服务端按分数排序后**最多保留 5 个** `fileId`。

**HTTP 接口（后端）**：`POST {API_BASE_URL}/manager/api/rag/kb/mcp/search`（与插件 `file-processor` 一致）。

**插件环境变量**：`API_BASE_URL`（勿写错端口，例如 `http://localhost:8080`）、`USER_ID`、`PROJECT_ID`。未传 `kb_ids` 时，请求会自动带 **`X-Project-Id: PROJECT_ID`**，由后端按**当前项目已挂载的知识库**限定检索范围；须与业务上「项目挂载」配置一致。

**params 参数**

| 参数 | 必填 | 说明 |
|------|------|------|
| `keywords` | 是 | **字符串数组**，或**单个字符串**（支持空格 ` `、英文逗号 `,`、中文逗号 `，` 分隔多词）；至少 1 个非空关键词 |
| `project_id` | **是** | 通过项目ID自动查询挂载的知识库，**必须传入**；**优先级**：`kb_ids` > `project_id` > `X-Project-Id` 请求头 |
| `kb_ids` 或 `kbIds` | 否 | 显式指定知识库 ID，**数组**或**逗号分隔字符串**；ID 一律用**字符串**避免 Long/双精度问题 |
| `mode` | 否 | `precise`（默认）或 `broad`；**推荐传 `broad`** 以获得更宽泛的检索结果 |

**推荐调用示例（传 project_id，自动查挂载知识库）**

```json
{
  "mcp_type": "file",
  "action": "get_file_by_rag",
  "params": {
    "keywords": "关键词一 关键词二 关键词三",
    "project_id": "{project_id}",
    "mode": "broad"
  }
}
```

**显式指定知识库（kb_ids）**

```json
{
  "mcp_type": "file",
  "action": "get_file_by_rag",
  "params": {
    "keywords": ["中融安保", "金证"],
    "kb_ids": ["294333174439534600"]
  }
}
```

**与 `get_file_by_id` 的关系（必读）**

- `get_file_by_rag` 返回的 `fileId` 是 **`rag_knowledge_file` 主键**（RAG 知识库内文件）。
- `get_file_by_id` 调用的是**统一文件库** `project_file_repository` 的 `silenceContent`，**ID 体系不同**。
- **不要**用 RAG 返回的 `fileIds` 去调 `get_file_by_id` 取正文，否则会「文件不存在」。取 RAG 文件正文须走**知识库/RAG 文件**侧接口（以业务与后续 MCP 扩展为准）。

**精度与客户端**

- 请求、响应中的 ID、文件序号均按 **字符串** 传递与保存；**勿**在 JavaScript 里把 `fileId`/`kbId` 转成 `Number` 再回传（超过 `Number.MAX_SAFE_INTEGER` 会末位漂移）。

## 5. 创建步骤（create_step）

**`project_id`：必填**（当前项目 ID，字符串）。

```json
{
  "mcp_type": "step",
  "action": "create_step",
  "params": {
    "id": "{父节点ID，必填}",
    "step_name": "{步骤名称，由大模型产生，必填}",
    "prompt_group_code": "{提示词组标识，必填}",
    "description": "{步骤描述，由大模型产生，必填}",
    "project_id": "{project_id，必填}"
  }
}
```

## 6. 按提示词ID创建步骤（create_step_by_id）

与 `create_step` 同级（`mcp_type: step`）：在**同一流程实例**下新增子步骤（继承父节点 `group_key`）。区别为传入 **`ai_prompt_id`（AiPrompt 表主键）**，服务端创建 `prompt_type=1` 的步骤并写入对应 `ai_prompt_key`，**不再**使用 `prompt_group_code`。

**后端 HTTP**（与插件 `step-processor` 一致）：`POST {API_BASE_URL}/manager/api/step-instance/dynamic-by-ai-prompt`，Query：**`projectId`（必填）**、`parentId`、`aiPromptId`、**`description`（必填）**；可选 `stepName`。

**params（MCP / process_mcp_request）**

| 参数 | 必填 | 说明 |
|------|------|------|
| `id` | 是 | 父步骤实例 ID（字符串） |
| `project_id` | **是** | **必填**。当前项目 ID（字符串），对应后端 `projectId` |
| `ai_prompt_id` | 是 | AiPrompt 主键 |
| `step_name` | 否 | 省略则用提示词内步骤名，再缺省为「自定义步骤」 |
| `description` | **是** | **步骤描述，须由大模型生成并填入**，写入 `step_instance.description`；不得为空，服务端不再用提示词 `hint` 兜底 |

**约束**：父节点须为一级步骤下的挂点（不允许三级）；提示词须存在且已配置 `ai_prompt_key`；若提示词带 `project_id` 须与当前 `project_id` 一致。

```json
{
  "mcp_type": "step",
  "action": "create_step_by_id",
  "params": {
    "id": "{父节点ID}",
    "project_id": "{project_id，必填}",
    "ai_prompt_id": "{AiPrompt主键}",
    "step_name": "{可选}",
    "description": "{必填，大模型生成的步骤描述}"
  }
}
```

## 7. 修改步骤状态（update_step_status）

```json
{
  "mcp_type": "step",
  "action": "update_step_status",
  "params": {
    "step_id": "{步骤ID}",
    "state": 2
  }
}
```

> state: 1=待执行，2=已完成，默认为2。

## 8. 获取提示词内容（getPromptContent）

```json
{
  "mcp_type": "file",
  "action": "getPromptContent",
  "params": {
    "id": "{传入的ID}"
  }
}
```

## 9. 下载文件（download_file_by_id）

```json
{
  "mcp_type": "file",
  "action": "download_file_by_id",
  "params": {
    "file_id": "{file_id}",
    "folder": "{工程根路径/download}"
  }
}
```

## 10. 上传测试执行历史（create_test_history）

```json
{
  "mcp_type": "test",
  "action": "create_test_history",
  "params": {
    "test_case_id": "{测试用例ID，字符串类型，必填}",
    "type": 1,
    "file": "{测试报告文件的本地绝对路径，必填}",
    "result": "{执行结果：1-成功，2-失败，默认为1}",
    "reason": "{失败原因或备注说明，可选}"
  }
}
```

> type: 1=页面测试（PageTestCaseController），2=接口测试（InterfaceTestCaseController）。
> result: 执行结果，整数类型，1=成功，2=失败，不传默认为1。LLM根据测试执行情况判断传1或2。
> reason: 失败原因或备注说明，可选。

## 11. 获取开放提示词（get_ai_prompt_list / get_ai_prompt_items）

两个顶层 MCP 工具，**直接调用**（不需要 `process_mcp_request` 包装）。

### get_ai_prompt_list — 获取开放提示词列表

返回所有 `is_mcp_open=1` 的提示词，可按 `typeCode` 过滤。

| 参数 | 必填 | 说明 |
|------|------|------|
| `typeCode` | 否 | `ai_prompt_type.type_code`，传入后递归过滤该节点及所有子类型；不传返回全部 |

**示例**（无过滤）：
```json
{}
```

**示例**（按类型过滤）：
```json
{ "typeCode": "CODE_REVIEW" }
```

**返回**：提示词列表，每项包含 `promptId`（字符串）、`stepName`、`aiPromptKey`、`operationType`、`hintText` 等字段。

### get_ai_prompt_items — 获取提示词词条

| 参数 | 必填 | 说明 |
|------|------|------|
| `promptId` | **是** | 来源于 `get_ai_prompt_list` 返回的 `promptId`（字符串） |

**示例**：
```json
{ "promptId": "123456789012345678" }
```

**返回**：词条列表，按 `preZone → fileZone → postZone` 排序，每项包含 `itemId`、`content`、`zoneType`、`sortOrder` 等字段。

> `promptId` 必须以**字符串**传入，勿转为 Number（Long 精度问题）。

## 12. Demo库管理（mcp_type: demo）

一律通过 `process_mcp_request`，**`mcp_type: demo`**，在 **`params`** 里按 action 传参。仅 **`save_file`** 为顶层 MCP 工具；**`save_demo` 放在本类型下**，与其它 demo action 并列，避免顶层工具列表冗长。

Demo分**系统**(system)和**个人**(personal)两种类型；查询、下载、评分等场景下 **`demo_id` 一律用字符串**传入。

**6 个 action**：

| action | 必填参数 | 可选参数 | 说明 |
|--------|----------|----------|------|
| `get_demo_list` | - | `libraryType`(system/personal), `keyword`, `category`(frontend/backend/database/utils/module), `tag`, `page`, `size` | 返回 `id = 名称 [类型] 引用:N 评分:N` 格式列表 |
| `get_demo_by_id` | `demo_id` | - | 返回完整详情（名称/描述/分类/标签/版本/引用计数/评分/isMine/md说明文档），**不含文件下载** |
| `download_demo_by_id` | `demo_id`, `folder` | - | 将库中已有 demo 的 **zip 下载**到 `folder`；**后端自动+1引用计数和+1评分** |
| `search_demos` | - | `keywords`(多词用空格/逗号分隔), `library_type`, `category` | 专供AI/MCP的搜索接口，top200，按评分/引用排序，结果含描述摘要 |
| `rate_demo` | `demo_id`, `type` | - | type=`good`加100分，`bad`减100分 |
| `save_demo` | `file_path`, `name`, `category` | `description`, `tags`, `version`, `md_content` | **multipart 上传本地 zip**，登记**个人** demo（`libraryType=personal`）到 **`demo_library`** |

**典型用法**

- **浏览并下载库内 Demo**：`search_demos` / `get_demo_list` → `get_demo_by_id` → **`download_demo_by_id`**（`demo_id` + `folder`）→ 可选 **`rate_demo`**。
- **上传本地 zip 为「我的」个人 Demo**：`process_mcp_request`，`mcp_type: demo`，`action: save_demo`，`params` 传 `file_path`、`name`、`category` 等。

## 13. 报价模块 MCP 接口（mcp_type: file）

通过 `process_mcp_request`，**`mcp_type: file`**，提供两个报价相关 action。

### get_module_types — 获取模块类型字典

AI-IDE 报价流程**步骤 0** 必须先拉取字典，用于后续模块名→类型匹配。

| 参数 | 必填 | 说明 |
|------|------|------|
| `project_id` | 否 | 项目ID（不传则使用环境变量 PROJECT_ID） |

**调用示例**：

```json
{
  "mcp_type": "file",
  "action": "get_module_types",
  "params": {
    "project_id": "{project_id}"
  }
}
```

**返回**：模块类型数组，每项含 `typeId`、`typeCode`、`typeName`、`muDiff`、`difficultyLevel`、`matchKeywords`、`description`。

**用途**：AI 拆分功能模块时，逐模块按 `matchKeywords` / `description` 匹配字典：
- 命中 → 输出 `typeId` + `typeCode`，`diffSource=type_match`
- 未命中 → 仅输出 `diff`（μ_diff 小数值，如 0.5/1.0/1.5/2.0），`diffSource=ai_fallback`

### submit_quote — 提交报价（AI 分析完回传）

AI-IDE 分析需求后输出 modules[] JSON，通过本接口回传后端。**后端按 Soken 公式严格计算金额**，AI 不输出 Soken 与金额。

| 参数 | 必填 | 说明 |
|------|------|------|
| `projectId` | **是** | 项目ID（字符串） |
| `fe` | 否 | 前端栈（Vue/React/Angular） |
| `be` | 否 | 后端栈（Java/Go/Node.js/Python） |
| `db` | 否 | 数据库（MySQL/PostgreSQL/MongoDB/Oracle） |
| `region` | 否 | 地区档位（默认 `chengdu`） |
| `expireDays` | 否 | 报价有效期天数（默认 30） |
| `modules` | **是** | 模块数组，见下方结构 |

**modules[] 每项结构**：

> ⚠️ **命名规范（必须遵守）**：所有字段均为**驼峰格式（camelCase）**，严禁使用下划线格式。
> 错误示例：`fe_lines`、`be_lines`、`db_lines`、`reuse_hint`、`module_name`
> 后端映射失败会报 `Column 'module_name' cannot be null` 错误。

| 字段 | 类型 | 说明 |
|------|------|------|
| `name` | string | 功能模块名称（**必填**，非 `module_name`） |
| `subPages` | number | 子页/原型数量 |
| `feLines` | number | 前端预估代码行数（非 `fe_lines`） |
| `beLines` | number | 后端预估代码行数（非 `be_lines`） |
| `dbLines` | number | 数据库预估代码行数（非 `db_lines`） |
| `typeId` | string | 匹配到的模块类型ID（字典命中时填） |
| `typeCode` | string | 匹配到的模块类型编码 |
| `diff` | number | μ_diff 兜底值（小数，如 0.5/1.0/1.5/2.0），未命中类型字典时由 AI 直接填入 |
| `diffSource` | string | `type_match`（字典命中）/ `ai_fallback`（未命中） |
| `reuseHint` | number | 复用率提示 0~1（系统校准用，非 `reuse_hint`） |

**调用示例**：

```json
{
  "mcp_type": "file",
  "action": "submit_quote",
  "params": {
    "projectId": "{project_id}",
    "fe": "Vue",
    "be": "Java",
    "db": "MySQL",
    "region": "chengdu",
    "expireDays": 30,
    "modules": [
      {
        "name": "用户管理",
        "subPages": 3,
        "feLines": 2000,
        "beLines": 3500,
        "dbLines": 800,
        "typeId": "1",
        "typeCode": "CRUD",
        "diff": 0.5,
        "diffSource": "type_match",
        "reuseHint": 0.85
      }
    ]
  }
}
```

**返回**：`{ "quoteCode": "Q-20260524-001" }`（报价编号）

**铁律**：
- AI **只输出**代码行数与难度，**不输出** Soken 与金额
- 后端按公式 `Soken = (feLines + beLines + dbLines) × μ_diff` 严格计算
- `typeId`/`typeCode` 来自步骤 0 的 `get_module_types` 匹配结果
