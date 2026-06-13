/**
 * 后端API封装模块
 * 封装AI文档分析系统的5个后端接口调用方法
 * 所有接口统一返回 { code, message, data } 格式
 */

/** 后端API基础路径，通过Vite代理转发至后端8300端口 */
const API_BASE = '/api'

/**
 * 通用请求方法
 * 封装fetch请求，统一处理响应解析和错误提示
 * @param {string} url - 请求路径（不含基础路径前缀）
 * @param {Object} options - fetch请求配置项
 * @param {Object} [options.body] - 请求体数据（JSON自动序列化）
 * @param {string} [options.method='POST'] - 请求方法
 * @returns {Promise<Object>} 后端响应数据 { code, message, data }
 * @throws {Error} 当网络异常或后端返回非200状态码时抛出错误
 */
async function request(url, options = {}) {
  /* 构建请求配置 */
  const config = {
    method: options.method || 'POST',
    ...options
  }

  /* 若存在body且非FormData，自动序列化为JSON并设置Content-Type */
  if (config.body && !(config.body instanceof FormData)) {
    config.headers = {
      'Content-Type': 'application/json',
      ...config.headers
    }
    config.body = JSON.stringify(config.body)
  }

  /* 发起请求并解析响应 */
  const response = await fetch(`${API_BASE}${url}`, config)

  /* 检查HTTP状态码 */
  if (!response.ok) {
    throw new Error(`请求失败: ${response.status} ${response.statusText}`)
  }

  /* 解析JSON响应体 */
  const result = await response.json()

  /* 检查业务状态码，非200视为业务错误 */
  if (result.code !== 200) {
    throw new Error(result.message || '请求失败')
  }

  return result
}

/**
 * 文件上传接口
 * 上传.docx文件至后端，解析文档内容并返回文档信息
 * @param {File} file - 用户选择的Word文件对象
 * @returns {Promise<Object>} 上传结果 { docId, fileName, fileSize, content, pageCount }
 */
export async function upload(file) {
  /* 构建multipart/form-data表单数据 */
  const formData = new FormData()
  formData.append('file', file)

  /* 发送上传请求，不设置Content-Type（浏览器自动设置boundary） */
  return request('/upload', {
    method: 'POST',
    body: formData
  })
}

/**
 * AI文档分析接口
 * 对上传的文档内容进行AI结构化分析，提取摘要和关键信息
 * @param {number} docId - 文档ID（上传接口返回）
 * @param {string} content - 文档全文内容（上传接口返回）
 * @returns {Promise<Object>} 分析结果 { summary, keyInfo: [{ id, category, value, confidence }] }
 */
export async function analyze(docId, content) {
  return request('/analyze', {
    method: 'POST',
    body: { docId, content }
  })
}

/**
 * 多轮对话接口
 * 与AI进行多轮对话，可选注入文档上下文
 * @param {Array<{role: string, content: string}>} messages - 对话消息列表
 * @param {number} [docId] - 文档ID（可选），存在时注入文档内容作为上下文
 * @returns {Promise<Object>} 对话结果 { apiDelta, displayMessages, done }
 */
export async function chat(messages, docId) {
  /* 构建请求体，docId可选 */
  const body = { messages }
  if (docId != null) {
    body.docId = docId
  }
  return request('/chat', {
    method: 'POST',
    body
  })
}

/**
 * 分析结果入库接口
 * 将AI提取的关键信息批量写入doc_analysis_result表
 * @param {number} docId - 文档ID
 * @param {Array<{category: string, content: string, confidence: string}>} results - 分析结果列表
 * @returns {Promise<Object>} 入库结果 { count }
 */
export async function outputToDb(docId, results) {
  return request('/output-db', {
    method: 'POST',
    body: { docId, results }
  })
}

/**
 * 保存对话记录接口
 * 将对话历史批量写入chat_history表
 * @param {string} sessionId - 会话ID
 * @param {Array<{role: string, content: string}>} messages - 对话消息列表
 * @returns {Promise<Object>} 保存结果 { count }
 */
export async function saveChat(sessionId, messages) {
  return request('/save-chat', {
    method: 'POST',
    body: { sessionId, messages }
  })
}

/**
 * 业务信息提取入库接口
 * 通过LLM分析对话内容，提取投标业务信息，按项目/包结构化入库
 * @param {number} docId - 文档ID
 * @param {Array<{role: string, content: string}>} messages - 对话消息列表
 * @returns {Promise<Object>} 提取结果 { projectId, packageCount }
 */
export async function extractBusiness(docId, messages) {
  return request('/extract-business', {
    method: 'POST',
    body: { docId, messages }
  })
}

/**
 * 分页查询项目列表接口
 * 查询bid_project及其关联的bid_package列表
 * @param {number} page 页码（从1开始）
 * @param {number} size 每页条数
 * @returns {Promise<Object>} 分页结果 { total, page, size, totalPages, projects }
 */
export async function getProjects(page = 1, size = 10) {
  return request(`/projects?page=${page}&size=${size}`, {
    method: 'GET'
  })
}

/**
 * 查询项目4表详情接口
 * 按项目ID查询招标基础信息、实质性条款、商务资质要求、商务评分细则
 * @param {number} projectId - 项目ID
 * @returns {Promise<Object>} 4表详情 { basicInfo, clauses, bizRequirements, scoreRules }
 */
export async function getProjectDetail(projectId) {
  return request(`/project-detail/${projectId}`, {
    method: 'GET'
  })
}
