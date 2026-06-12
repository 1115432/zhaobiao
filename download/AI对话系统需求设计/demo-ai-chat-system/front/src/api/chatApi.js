/**
 * API请求模块 - AI对话系统全部后端接口封装
 * 包含对话、消息、MCP、Skill、Rule五大模块的HTTP请求方法
 * 统一响应格式：{ code, msg, data }
 */

/* ── 基础配置 ── */

/** 后端服务基础地址 */
const BASE_URL = 'http://localhost:8300'

/**
 * 通用请求方法 - 封装fetch调用，统一处理响应格式
 * @param {string} url - 请求路径（不含基础地址）
 * @param {object} options - fetch请求配置
 * @returns {Promise<object>} 解析后的响应数据 { code, msg, data }
 */
async function request(url, options = {}) {
  /* 合并默认请求头 */
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers
  }
  /* 发起请求 */
  let res
  try {
    res = await fetch(BASE_URL + url, { ...options, headers })
  } catch (e) {
    /* 网络错误处理 - 服务器无响应或网络不通 */
    throw new Error('网络错误，无法连接服务器')
  }
  /* HTTP状态码检查 */
  if (!res.ok) {
    throw new Error(`请求失败（HTTP ${res.status}）`)
  }
  /* 解析JSON响应 */
  let json
  try {
    json = await res.json()
  } catch (e) {
    /* 非JSON响应处理 */
    throw new Error('服务器返回了非预期的响应格式')
  }
  /* 业务错误处理 */
  if (json.code !== 200) {
    throw new Error(json.msg || '请求失败')
  }
  return json
}

/* ══════════════════════════════════════
 * 对话管理接口 - ChatController
 * 基础路径：/api/chat
 * ══════════════════════════════════════ */

const chatApi = {
  /**
   * 创建新对话 - 默认使用deepseek模型
   * POST /api/chat/create
   * @returns {Promise<object>} 新建对话信息 { id, chatName, modelKey, createTime }
   */
  create() {
    return request('/api/chat/create', { method: 'POST' })
  },

  /**
   * 发送消息并获取AI回复 - 含MCP工具调用循环
   * POST /api/chat/send
   * @param {object} data - 请求参数 { chatId, content }
   * @returns {Promise<object>} AI回复消息列表
   */
  send(data) {
    return request('/api/chat/send', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 分页查询对话列表
   * POST /api/chat/list
   * @param {object} data - 查询参数 { pageNum, pageSize, modelKey?, keyword? }
   * @returns {Promise<object>} 分页结果 { list, total, pageNum, pageSize }
   */
  list(data) {
    return request('/api/chat/list', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 重命名对话
   * PUT /api/chat/rename/{id}?name=xxx
   * @param {string} id - 对话ID
   * @param {string} name - 新名称
   * @returns {Promise<object>} 操作结果
   */
  rename(id, name) {
    return request(`/api/chat/rename/${id}?name=${encodeURIComponent(name)}`, {
      method: 'PUT'
    })
  },

  /**
   * 删除对话（逻辑删除）
   * DELETE /api/chat/delete/{id}
   * @param {string} id - 对话ID
   * @returns {Promise<object>} 操作结果
   */
  delete(id) {
    return request(`/api/chat/delete/${id}`, { method: 'DELETE' })
  },

  /**
   * 切换对话模型
   * PUT /api/chat/switchModel/{id}?modelKey=xxx
   * @param {string} id - 对话ID
   * @param {string} modelKey - 模型标识(deepseek/glm/kimi)
   * @returns {Promise<object>} 操作结果
   */
  switchModel(id, modelKey) {
    return request(`/api/chat/switchModel/${id}?modelKey=${encodeURIComponent(modelKey)}`, {
      method: 'PUT'
    })
  },

  /**
   * 分页查询对话消息
   * POST /api/chat/messages
   * @param {object} data - 查询参数 { chatId, pageNum, pageSize }
   * @returns {Promise<object>} 分页消息结果
   */
  messageList(data) {
    return request('/api/chat/messages', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 删除单条消息
   * DELETE /api/chat/message/{id}
   * @param {string} id - 消息ID
   * @returns {Promise<object>} 操作结果
   */
  deleteMessage(id) {
    return request(`/api/chat/message/${id}`, { method: 'DELETE' })
  }
}

/* ══════════════════════════════════════
 * MCP管理接口 - McpController
 * 基础路径：/api/mcp
 * ══════════════════════════════════════ */

const mcpApi = {
  /**
   * 新增MCP服务器配置
   * POST /api/mcp/add
   * @param {object} data - MCP配置 { mcpName, connType, command?, sseUrl?, envVars?, description? }
   * @returns {Promise<object>} 操作结果
   */
  add(data) {
    return request('/api/mcp/add', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 更新MCP服务器配置
   * PUT /api/mcp/update/{id}
   * @param {string} id - MCP配置ID
   * @param {object} data - 更新数据 { mcpName, connType, command?, sseUrl?, envVars?, description? }
   * @returns {Promise<object>} 操作结果
   */
  update(id, data) {
    return request(`/api/mcp/update/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data)
    })
  },

  /**
   * 删除MCP服务器
   * DELETE /api/mcp/delete/{id}
   * @param {string} id - MCP配置ID
   * @returns {Promise<object>} 操作结果
   */
  delete(id) {
    return request(`/api/mcp/delete/${id}`, { method: 'DELETE' })
  },

  /**
   * 分页查询MCP列表
   * POST /api/mcp/list
   * @param {object} data - 查询参数 { pageNum, pageSize, keyword? }
   * @returns {Promise<object>} 分页结果
   */
  list(data) {
    return request('/api/mcp/list', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 切换启用/禁用状态
   * PUT /api/mcp/toggleEnabled/{id}
   * @param {string} id - MCP配置ID
   * @returns {Promise<object>} 操作结果
   */
  toggleEnabled(id) {
    return request(`/api/mcp/toggleEnabled/${id}`, { method: 'PUT' })
  },

  /**
   * 重新加载全部MCP并检测连通性
   * POST /api/mcp/reloadAll
   * @returns {Promise<object>} 各服务器在线状态列表
   */
  reloadAll() {
    return request('/api/mcp/reloadAll', { method: 'POST' })
  },

  /**
   * 查看MCP配置JSON
   * GET /api/mcp/json/{id}
   * @param {string} id - MCP配置ID
   * @returns {Promise<object>} JSON字符串
   */
  viewJson(id) {
    return request(`/api/mcp/json/${id}`)
  }
}

/* ══════════════════════════════════════
 * 技能管理接口 - SkillController
 * 基础路径：/api/skill
 * ══════════════════════════════════════ */

const skillApi = {
  /**
   * 新增技能
   * POST /api/skill/add
   * @param {object} data - 技能配置 { skillName, description?, mcpId?, skillContent? }
   * @returns {Promise<object>} 操作结果
   */
  add(data) {
    return request('/api/skill/add', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 更新技能
   * PUT /api/skill/update/{id}
   * @param {string} id - 技能ID
   * @param {object} data - 更新数据 { skillName, description?, mcpId?, skillContent? }
   * @returns {Promise<object>} 操作结果
   */
  update(id, data) {
    return request(`/api/skill/update/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data)
    })
  },

  /**
   * 删除技能
   * DELETE /api/skill/delete/{id}
   * @param {string} id - 技能ID
   * @returns {Promise<object>} 操作结果
   */
  delete(id) {
    return request(`/api/skill/delete/${id}`, { method: 'DELETE' })
  },

  /**
   * 分页查询技能列表
   * POST /api/skill/list
   * @param {object} data - 查询参数 { pageNum, pageSize, keyword? }
   * @returns {Promise<object>} 分页结果
   */
  list(data) {
    return request('/api/skill/list', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 切换启用/禁用状态
   * PUT /api/skill/toggleEnabled/{id}
   * @param {string} id - 技能ID
   * @returns {Promise<object>} 操作结果
   */
  toggleEnabled(id) {
    return request(`/api/skill/toggleEnabled/${id}`, { method: 'PUT' })
  }
}

/* ══════════════════════════════════════
 * 规则管理接口 - RuleController
 * 基础路径：/api/rule
 * ══════════════════════════════════════ */

const ruleApi = {
  /**
   * 新增规则
   * POST /api/rule/add
   * @param {object} data - 规则配置 { ruleName, ruleContent, priority }
   * @returns {Promise<object>} 操作结果
   */
  add(data) {
    return request('/api/rule/add', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 更新规则
   * PUT /api/rule/update/{id}
   * @param {string} id - 规则ID
   * @param {object} data - 更新数据 { ruleName, ruleContent, priority }
   * @returns {Promise<object>} 操作结果
   */
  update(id, data) {
    return request(`/api/rule/update/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data)
    })
  },

  /**
   * 删除规则
   * DELETE /api/rule/delete/{id}
   * @param {string} id - 规则ID
   * @returns {Promise<object>} 操作结果
   */
  delete(id) {
    return request(`/api/rule/delete/${id}`, { method: 'DELETE' })
  },

  /**
   * 分页查询规则列表
   * POST /api/rule/list
   * @param {object} data - 查询参数 { pageNum, pageSize, keyword? }
   * @returns {Promise<object>} 分页结果
   */
  list(data) {
    return request('/api/rule/list', {
      method: 'POST',
      body: JSON.stringify(data)
    })
  },

  /**
   * 切换启用/禁用状态
   * PUT /api/rule/toggleEnabled/{id}
   * @param {string} id - 规则ID
   * @returns {Promise<object>} 操作结果
   */
  toggleEnabled(id) {
    return request(`/api/rule/toggleEnabled/${id}`, { method: 'PUT' })
  },

  /**
   * 规则优先级上移
   * PUT /api/rule/moveUp/{id}
   * @param {string} id - 规则ID
   * @returns {Promise<object>} 操作结果
   */
  moveUp(id) {
    return request(`/api/rule/moveUp/${id}`, { method: 'PUT' })
  },

  /**
   * 规则优先级下移
   * PUT /api/rule/moveDown/{id}
   * @param {string} id - 规则ID
   * @returns {Promise<object>} 操作结果
   */
  moveDown(id) {
    return request(`/api/rule/moveDown/${id}`, { method: 'PUT' })
  }
}

/* ── 导出全部API模块 ── */
export { chatApi, mcpApi, skillApi, ruleApi }
