/**
 * MCP服务器 - AI对话系统业务API封装
 *
 * 不直接操作数据库，而是通过后端REST API（Spring Boot, port 8300）进行业务操作。
 * 每个MCP工具对应一个后端Controller接口，保证数据一致性、权限校验和业务逻辑正确。
 *
 * 工具清单：
 * - chat_create: 创建新对话
 * - chat_send: 发送消息并获取AI回复
 * - chat_list: 分页查询对话列表
 * - chat_rename: 重命名对话
 * - chat_delete: 删除对话
 * - chat_switch_model: 切换对话模型
 * - chat_messages: 分页查询对话消息
 * - chat_delete_message: 删除单条消息
 * - mcp_add: 新增MCP服务器配置
 * - mcp_update: 更新MCP服务器配置
 * - mcp_delete: 删除MCP服务器
 * - mcp_list: 分页查询MCP列表
 * - mcp_toggle: 切换MCP启用/禁用
 * - mcp_reload: 重新加载全部MCP
 * - mcp_view_json: 查看MCP配置JSON
 * - skill_add: 新增技能
 * - skill_update: 更新技能
 * - skill_delete: 删除技能
 * - skill_list: 分页查询技能列表
 * - skill_toggle: 切换技能启用/禁用
 * - rule_add: 新增规则
 * - rule_update: 更新规则
 * - rule_delete: 删除规则
 * - rule_list: 分页查询规则列表
 * - rule_toggle: 切换规则启用/禁用
 * - rule_move_up: 规则优先级上移
 * - rule_move_down: 规则优先级下移
 */

import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { z } from "zod";

// 后端API基础地址
const API_BASE = process.env.API_BASE || "http://localhost:8300";

/**
 * 通用HTTP请求方法
 * @param {string} method HTTP方法
 * @param {string} path API路径
 * @param {object|null} body 请求体
 * @param {object|null} query 查询参数
 * @returns {Promise<object>} 响应数据
 */
async function apiCall(method, path, body = null, query = null) {
  let url = `${API_BASE}${path}`;
  if (query) {
    const params = new URLSearchParams();
    for (const [k, v] of Object.entries(query)) {
      if (v !== undefined && v !== null) params.append(k, String(v));
    }
    const qs = params.toString();
    if (qs) url += `?${qs}`;
  }

  const opts = {
    method,
    headers: { "Content-Type": "application/json" },
  };
  if (body && !["GET", "DELETE"].includes(method)) {
    opts.body = JSON.stringify(body);
  }

  const resp = await fetch(url, opts);
  const data = await resp.json();
  if (data.code !== 200) {
    return { error: data.msg || "请求失败", code: data.code };
  }
  return { success: true, data: data.data };
}

// 创建MCP服务器
const server = new McpServer({
  name: "ai-chat-api",
  version: "1.0.0",
});

// ==================== 对话管理 ====================

server.tool("chat_create", "创建新AI对话", {}, async () => {
  const r = await apiCall("POST", "/api/chat/create");
  return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
});

server.tool(
  "chat_send",
  "发送消息并获取AI回复。chatId为对话ID，content为消息内容",
  { chatId: z.string().describe("对话ID"), content: z.string().describe("消息内容") },
  async ({ chatId, content }) => {
    const r = await apiCall("POST", "/api/chat/send", { chatId, content });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_list",
  "分页查询对话列表。可选modelKey按模型筛选，keyword按名称搜索",
  {
    pageNum: z.number().optional().describe("页码，默认1"),
    pageSize: z.number().optional().describe("每页条数，默认10"),
    modelKey: z.string().optional().describe("模型标识筛选(deepseek/glm/kimi)"),
    keyword: z.string().optional().describe("按对话名称搜索"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/chat/list", {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      modelKey: params.modelKey,
      keyword: params.keyword,
    });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_rename",
  "重命名对话。id为对话ID，name为新名称",
  { id: z.string().describe("对话ID"), name: z.string().describe("新名称") },
  async ({ id, name }) => {
    const r = await apiCall("PUT", `/api/chat/rename/${id}`, null, { name });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_delete",
  "删除对话（逻辑删除）。id为对话ID",
  { id: z.string().describe("对话ID") },
  async ({ id }) => {
    const r = await apiCall("DELETE", `/api/chat/delete/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_switch_model",
  "切换对话模型。id为对话ID，modelKey为新模型标识(deepseek/glm/kimi)",
  { id: z.string().describe("对话ID"), modelKey: z.string().describe("模型标识(deepseek/glm/kimi)") },
  async ({ id, modelKey }) => {
    const r = await apiCall("PUT", `/api/chat/switchModel/${id}`, null, { modelKey });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_messages",
  "分页查询对话消息。chatId为对话ID",
  {
    chatId: z.string().describe("对话ID"),
    pageNum: z.number().optional().describe("页码，默认1"),
    pageSize: z.number().optional().describe("每页条数，默认20"),
  },
  async ({ chatId, pageNum, pageSize }) => {
    const r = await apiCall("POST", "/api/chat/messages", {
      chatId,
      pageNum: pageNum || 1,
      pageSize: pageSize || 20,
    });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "chat_delete_message",
  "删除单条消息。id为消息ID",
  { id: z.string().describe("消息ID") },
  async ({ id }) => {
    const r = await apiCall("DELETE", `/api/chat/message/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

// ==================== MCP管理 ====================

server.tool(
  "mcp_add",
  "新增MCP服务器配置。connType为连接方式(stdio/sse)，stdio需填command，sse需填sseUrl",
  {
    mcpName: z.string().describe("服务器名称"),
    connType: z.string().describe("连接方式(stdio/sse)"),
    command: z.string().optional().describe("启动命令(stdio方式)"),
    sseUrl: z.string().optional().describe("SSE地址(sse方式)"),
    envVars: z.string().optional().describe("环境变量JSON"),
    description: z.string().optional().describe("描述"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/mcp/add", params);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "mcp_update",
  "更新MCP服务器配置。id为MCP配置ID",
  {
    id: z.string().describe("MCP配置ID"),
    mcpName: z.string().optional().describe("服务器名称"),
    connType: z.string().optional().describe("连接方式(stdio/sse)"),
    command: z.string().optional().describe("启动命令"),
    sseUrl: z.string().optional().describe("SSE地址"),
    envVars: z.string().optional().describe("环境变量JSON"),
    description: z.string().optional().describe("描述"),
  },
  async ({ id, ...rest }) => {
    const r = await apiCall("PUT", `/api/mcp/update/${id}`, rest);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "mcp_delete",
  "删除MCP服务器。id为MCP配置ID",
  { id: z.string().describe("MCP配置ID") },
  async ({ id }) => {
    const r = await apiCall("DELETE", `/api/mcp/delete/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "mcp_list",
  "分页查询MCP服务器列表",
  {
    pageNum: z.number().optional().describe("页码，默认1"),
    pageSize: z.number().optional().describe("每页条数，默认10"),
    keyword: z.string().optional().describe("按名称搜索"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/mcp/list", {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      keyword: params.keyword,
    });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "mcp_toggle",
  "切换MCP服务器启用/禁用状态。id为MCP配置ID",
  { id: z.string().describe("MCP配置ID") },
  async ({ id }) => {
    const r = await apiCall("PUT", `/api/mcp/toggleEnabled/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool("mcp_reload", "重新加载全部MCP服务器并检测连通性", {}, async () => {
  const r = await apiCall("POST", "/api/mcp/reloadAll");
  return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
});

server.tool(
  "mcp_view_json",
  "查看MCP服务器配置JSON。id为MCP配置ID",
  { id: z.string().describe("MCP配置ID") },
  async ({ id }) => {
    const r = await apiCall("GET", `/api/mcp/json/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

// ==================== 技能管理 ====================

server.tool(
  "skill_add",
  "新增技能。skillName必填，mcpId可选关联MCP服务器",
  {
    skillName: z.string().describe("技能名称"),
    description: z.string().optional().describe("描述"),
    mcpId: z.string().optional().describe("关联MCP服务器ID"),
    skillContent: z.string().optional().describe("技能内容定义"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/skill/add", params);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "skill_update",
  "更新技能。id为技能ID",
  {
    id: z.string().describe("技能ID"),
    skillName: z.string().optional().describe("技能名称"),
    description: z.string().optional().describe("描述"),
    mcpId: z.string().optional().describe("关联MCP服务器ID"),
    skillContent: z.string().optional().describe("技能内容定义"),
  },
  async ({ id, ...rest }) => {
    const r = await apiCall("PUT", `/api/skill/update/${id}`, rest);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "skill_delete",
  "删除技能。id为技能ID",
  { id: z.string().describe("技能ID") },
  async ({ id }) => {
    const r = await apiCall("DELETE", `/api/skill/delete/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "skill_list",
  "分页查询技能列表",
  {
    pageNum: z.number().optional().describe("页码，默认1"),
    pageSize: z.number().optional().describe("每页条数，默认10"),
    keyword: z.string().optional().describe("按名称搜索"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/skill/list", {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      keyword: params.keyword,
    });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "skill_toggle",
  "切换技能启用/禁用状态。id为技能ID",
  { id: z.string().describe("技能ID") },
  async ({ id }) => {
    const r = await apiCall("PUT", `/api/skill/toggleEnabled/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

// ==================== 规则管理 ====================

server.tool(
  "rule_add",
  "新增规则。ruleName和ruleContent必填，priority为high/medium/low",
  {
    ruleName: z.string().describe("规则名称"),
    ruleContent: z.string().describe("规则内容"),
    priority: z.string().describe("优先级(high/medium/low)"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/rule/add", params);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_update",
  "更新规则。id为规则ID",
  {
    id: z.string().describe("规则ID"),
    ruleName: z.string().optional().describe("规则名称"),
    ruleContent: z.string().optional().describe("规则内容"),
    priority: z.string().optional().describe("优先级(high/medium/low)"),
  },
  async ({ id, ...rest }) => {
    const r = await apiCall("PUT", `/api/rule/update/${id}`, rest);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_delete",
  "删除规则。id为规则ID",
  { id: z.string().describe("规则ID") },
  async ({ id }) => {
    const r = await apiCall("DELETE", `/api/rule/delete/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_list",
  "分页查询规则列表",
  {
    pageNum: z.number().optional().describe("页码，默认1"),
    pageSize: z.number().optional().describe("每页条数，默认10"),
    keyword: z.string().optional().describe("按名称搜索"),
  },
  async (params) => {
    const r = await apiCall("POST", "/api/rule/list", {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      keyword: params.keyword,
    });
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_toggle",
  "切换规则启用/禁用状态。id为规则ID",
  { id: z.string().describe("规则ID") },
  async ({ id }) => {
    const r = await apiCall("PUT", `/api/rule/toggleEnabled/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_move_up",
  "规则优先级上移。id为规则ID",
  { id: z.string().describe("规则ID") },
  async ({ id }) => {
    const r = await apiCall("PUT", `/api/rule/moveUp/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

server.tool(
  "rule_move_down",
  "规则优先级下移。id为规则ID",
  { id: z.string().describe("规则ID") },
  async ({ id }) => {
    const r = await apiCall("PUT", `/api/rule/moveDown/${id}`);
    return { content: [{ type: "text", text: JSON.stringify(r, null, 2) }] };
  }
);

// 启动MCP服务器
async function main() {
  const transport = new StdioServerTransport();
  await server.connect(transport);
  console.error("[mcp-ai-chat-api] MCP服务器已启动，API地址: " + API_BASE);
}

main().catch((err) => {
  console.error("[mcp-ai-chat-api] 启动失败:", err);
  process.exit(1);
});
