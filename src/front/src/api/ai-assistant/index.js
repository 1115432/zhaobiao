/**
 * AI智能助手模块 API 接口
 * 对接后端 /ai-assistant 路由
 */
import request from '@/utils/request'

// ============================================================
// 招标文件解析模块
// ============================================================

/**
 * 按项目查询解析结果列表
 * @param {Object} query 查询参数（projectId, pageNum, pageSize）
 */
export function listParseFiles(query) {
  return request({
    url: '/ai-assistant/parse/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取解析结果详情
 * @param {String} id 解析结果ID
 */
export function getParseResult(id) {
  return request({
    url: '/ai-assistant/parse/' + id,
    method: 'get'
  })
}

/**
 * 通用文件上传（招标文件等，对接 /common/upload）
 * @param {File} file 本地文件对象
 */
export function uploadCommonFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/common/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 新增解析结果（启动AI解析）
 * @param {Object} data 解析结果数据
 */
export function startParse(data) {
  return request({
    url: '/ai-assistant/parse',
    method: 'post',
    data: data
  })
}

/**
 * 更新解析结果
 * @param {Object} data 解析结果数据
 */
export function updateParseResult(data) {
  return request({
    url: '/ai-assistant/parse',
    method: 'put',
    data: data
  })
}

/**
 * 更新解析状态
 * @param {String} id 解析结果ID
 * @param {String} parseStatus 新状态
 */
export function updateParseStatus(id, parseStatus) {
  return request({
    url: '/ai-assistant/parse/' + id + '/status',
    method: 'put',
    params: { parseStatus }
  })
}

/**
 * 删除解析结果
 * @param {String} id 解析结果ID
 */
export function deleteParseResult(id) {
  return request({
    url: '/ai-assistant/parse/' + id,
    method: 'delete'
  })
}

// ============================================================
// 投标文件生成模块
// ============================================================

/**
 * 按项目查询生成任务列表
 * @param {Object} query 查询参数（projectId, pageNum, pageSize）
 */
export function listGenerateTasks(query) {
  return request({
    url: '/ai-assistant/generate/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取生成任务详情
 * @param {String} id 任务ID
 */
export function getGenerateDetail(id) {
  return request({
    url: '/ai-assistant/generate/' + id,
    method: 'get'
  })
}

/**
 * 新增生成任务（启动AI生成）
 * @param {Object} data 生成任务数据
 */
export function startGenerate(data) {
  return request({
    url: '/ai-assistant/generate',
    method: 'post',
    data: data
  })
}

/**
 * 更新生成任务
 * @param {Object} data 生成任务数据
 */
export function updateGenerateTask(data) {
  return request({
    url: '/ai-assistant/generate',
    method: 'put',
    data: data
  })
}

/**
 * 更新生成状态
 * @param {String} id 任务ID
 * @param {String} generateStatus 生成状态
 */
export function updateGenerateStatus(id, generateStatus) {
  return request({
    url: '/ai-assistant/generate/' + id + '/status',
    method: 'put',
    params: { generateStatus }
  })
}

/**
 * 审核生成任务
 * @param {String} id 任务ID
 * @param {String} reviewStatus 审核状态
 * @param {String} reviewComment 审核意见
 */
export function reviewGenerateTask(id, reviewStatus, reviewComment) {
  return request({
    url: '/ai-assistant/generate/' + id + '/review',
    method: 'put',
    params: { reviewStatus, reviewComment }
  })
}

/**
 * 删除生成任务
 * @param {String} id 任务ID
 */
export function deleteGenerateTask(id) {
  return request({
    url: '/ai-assistant/generate/' + id,
    method: 'delete'
  })
}

// ============================================================
// 文件智能检查模块
// ============================================================

/**
 * 按项目查询检查报告列表
 * @param {Object} query 查询参数（projectId, pageNum, pageSize）
 */
export function listCheckReports(query) {
  return request({
    url: '/ai-assistant/check/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取检查报告详情
 * @param {String} id 报告ID
 */
export function getCheckResult(id) {
  return request({
    url: '/ai-assistant/check/' + id,
    method: 'get'
  })
}

/**
 * 新增检查报告（启动AI检查）
 * @param {Object} data 检查报告数据
 */
export function startCheck(data) {
  return request({
    url: '/ai-assistant/check',
    method: 'post',
    data: data
  })
}

/**
 * 更新检查报告
 * @param {Object} data 检查报告数据
 */
export function updateCheckReport(data) {
  return request({
    url: '/ai-assistant/check',
    method: 'put',
    data: data
  })
}

/**
 * 更新检查状态
 * @param {String} id 报告ID
 * @param {String} checkStatus 检查状态
 */
export function updateCheckStatus(id, checkStatus) {
  return request({
    url: '/ai-assistant/check/' + id + '/status',
    method: 'put',
    params: { checkStatus }
  })
}

/**
 * 删除检查报告
 * @param {String} id 报告ID
 */
export function deleteCheckReport(id) {
  return request({
    url: '/ai-assistant/check/' + id,
    method: 'delete'
  })
}

// ============================================================
// 偏离表模块
// ============================================================

/**
 * 按项目查询偏离项列表
 * @param {Object} query 查询参数（projectId, deviationType, pageNum, pageSize）
 */
export function getDeviationTable(query) {
  return request({
    url: '/ai-assistant/deviation/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取偏离项详情
 * @param {String} id 偏离项ID
 */
export function getDeviationItem(id) {
  return request({
    url: '/ai-assistant/deviation/' + id,
    method: 'get'
  })
}

/**
 * 新增偏离项
 * @param {Object} data 偏离项数据
 */
export function addDeviationItem(data) {
  return request({
    url: '/ai-assistant/deviation',
    method: 'post',
    data: data
  })
}

/**
 * 批量新增偏离项
 * @param {Array} list 偏离项列表
 */
export function batchAddDeviationItems(list) {
  return request({
    url: '/ai-assistant/deviation/batch',
    method: 'post',
    data: list
  })
}

/**
 * 更新偏离项
 * @param {Object} data 偏离项数据
 */
export function updateDeviationItem(data) {
  return request({
    url: '/ai-assistant/deviation',
    method: 'put',
    data: data
  })
}

/**
 * 删除偏离项
 * @param {String} id 偏离项ID
 */
export function deleteDeviationItem(id) {
  return request({
    url: '/ai-assistant/deviation/' + id,
    method: 'delete'
  })
}

// ============================================================
// 合规审查模块
// ============================================================

/**
 * 按项目查询合规审查项列表
 * @param {Object} query 查询参数（projectId, category, status, pageNum, pageSize）
 */
export function getComplianceResult(query) {
  return request({
    url: '/ai-assistant/compliance/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取合规审查项详情
 * @param {String} id 审查项ID
 */
export function getComplianceItem(id) {
  return request({
    url: '/ai-assistant/compliance/' + id,
    method: 'get'
  })
}

/**
 * 新增合规审查项
 * @param {Object} data 审查项数据
 */
export function addComplianceItem(data) {
  return request({
    url: '/ai-assistant/compliance',
    method: 'post',
    data: data
  })
}

/**
 * 批量新增合规审查项
 * @param {Array} list 审查项列表
 */
export function batchAddComplianceItems(list) {
  return request({
    url: '/ai-assistant/compliance/batch',
    method: 'post',
    data: list
  })
}

/**
 * 更新合规审查项
 * @param {Object} data 审查项数据
 */
export function updateComplianceItem(data) {
  return request({
    url: '/ai-assistant/compliance',
    method: 'put',
    data: data
  })
}

/**
 * 启动合规审查
 * @param {Object} data 审查数据（projectId, complianceStatus）
 */
export function startCompliance(data) {
  return request({
    url: '/ai-assistant/compliance',
    method: 'post',
    data: data
  })
}

/**
 * 更新合规审查状态（通过更新合规审查项实现）
 * @param {String} id 审查项ID
 * @param {String} complianceStatus 审查状态
 */
export function updateComplianceStatus(id, complianceStatus) {
  return request({
    url: '/ai-assistant/compliance',
    method: 'put',
    data: { id, complianceStatus }
  })
}

/**
 * 删除合规审查项
 * @param {String} id 审查项ID
 */
export function deleteComplianceItem(id) {
  return request({
    url: '/ai-assistant/compliance/' + id,
    method: 'delete'
  })
}

// ============================================================
// 风险预警模块
// ============================================================

/**
 * 按项目查询风险预警列表
 * @param {Object} query 查询参数（projectId, pageNum, pageSize）
 */
export function listRisks(query) {
  return request({
    url: '/ai-assistant/risk/list',
    method: 'get',
    params: query
  })
}

/**
 * 按条件查询风险预警列表
 * @param {Object} query 查询参数（riskType, riskLevel, status, pageNum, pageSize）
 */
export function queryRisks(query) {
  return request({
    url: '/ai-assistant/risk/query',
    method: 'get',
    params: query
  })
}

/**
 * 获取风险预警详情
 * @param {String} id 风险ID
 */
export function getRiskAlert(id) {
  return request({
    url: '/ai-assistant/risk/' + id,
    method: 'get'
  })
}

/**
 * 新增风险预警
 * @param {Object} data 风险预警数据
 */
export function addRiskAlert(data) {
  return request({
    url: '/ai-assistant/risk',
    method: 'post',
    data: data
  })
}

/**
 * 更新风险预警
 * @param {Object} data 风险预警数据
 */
export function updateRiskAlert(data) {
  return request({
    url: '/ai-assistant/risk',
    method: 'put',
    data: data
  })
}

/**
 * 更新风险预警状态（调用handle接口）
 * @param {String} id 风险ID
 * @param {String} handleStatus 处理状态
 */
export function updateRiskStatus(id, handleStatus) {
  return request({
    url: '/ai-assistant/risk/' + id + '/handle',
    method: 'put',
    params: { status: handleStatus }
  })
}

/**
 * 处理风险预警
 * @param {String} id 风险ID
 * @param {String} status 处理状态
 */
export function handleRiskAlert(id, status) {
  return request({
    url: '/ai-assistant/risk/' + id + '/handle',
    method: 'put',
    params: { status }
  })
}

/**
 * 删除风险预警
 * @param {String} id 风险ID
 */
export function deleteRiskAlert(id) {
  return request({
    url: '/ai-assistant/risk/' + id,
    method: 'delete'
  })
}

// ============================================================
// AI 编排接口（解析/生成/检查闭环）
// ============================================================

/**
 * 触发 AI 招标文件解析
 * @param {String} id 解析记录ID
 */
export function executeParse(id) {
  return request({
    url: '/ai-assistant/parse/' + id + '/execute',
    method: 'post',
    timeout: 180000
  })
}

/**
 * 参标决策
 * @param {String} id 解析记录ID
 * @param {Object} data { decision: bid|abandon, reason }
 */
export function submitBidDecision(id, data) {
  return request({
    url: '/ai-assistant/parse/' + id + '/decision',
    method: 'put',
    data: data
  })
}

/**
 * 按解析结果推荐模板
 * @param {String} parseResultId 解析记录ID
 */
export function recommendTemplate(parseResultId) {
  return request({
    url: '/ai-assistant/generate/recommend',
    method: 'get',
    params: { parseResultId }
  })
}

/**
 * 触发 AI 投标文件生成
 * @param {String} id 生成任务ID
 * @param {Object} data 可选 { templateId, parseResultId }
 */
export function executeGenerate(id, data) {
  return request({
    url: '/ai-assistant/generate/' + id + '/execute',
    method: 'post',
    data: data || {},
    timeout: 300000
  })
}

/**
 * 偏离表导出
 * @param {String} id 生成任务ID
 * @param {String} format 导出格式 excel/word
 */
export function exportDeviation(id, format) {
  return request({
    url: '/ai-assistant/generate/' + id + '/deviation/export',
    method: 'get',
    params: { format: format || 'excel' },
    responseType: 'blob'
  })
}

/**
 * 触发 AI 智能检查
 * @param {String} id 检查报告ID
 * @param {Object} data 可选 { parseResultId, generateTaskId, bidFileUrl }
 */
export function executeCheck(id, data) {
  return request({
    url: '/ai-assistant/check/' + id + '/execute',
    method: 'post',
    data: data || {},
    timeout: 180000
  })
}

/**
 * 标记检查问题为已修复
 * @param {String} id 检查报告ID
 * @param {Object} data { itemName, severity }
 */
export function ackCheckIssue(id, data) {
  return request({
    url: '/ai-assistant/check/' + id + '/ack-issue',
    method: 'put',
    data: data
  })
}

/**
 * 导出检查报告
 * @param {String} id 检查报告ID
 * @param {Object} params { format }
 */
export function exportCheckReport(id, params) {
  return request({
    url: '/ai-assistant/check/' + id + '/export',
    method: 'get',
    params: params || { format: 'pdf' },
    responseType: 'blob'
  })
}

/**
 * 提交检查报告至协同审批
 * @param {String} id 检查报告ID
 */
export function submitCheckApproval(id) {
  return request({
    url: '/ai-assistant/check/' + id + '/submit-approval',
    method: 'post'
  })
}

// ============================================================
// 项目知识库挂载（KbMountBar 使用，后端未实现时降级 localStorage）
// ============================================================

/**
 * 查询项目已挂载知识库列表
 * @param {String} projectId 项目ID
 */
export function listProjectKbMounts(projectId) {
  return request({
    url: '/project/mount/list',
    method: 'get',
    params: { projectId },
    skipErrorHandler: true
  })
}

// ============================================================
// AI 助手对话模块（招标文件解析页 AiChatPanel）
// ============================================================

/** 可选大模型列表（与后端 modelCode 一致） */
export const CHAT_MODELS = [
  { value: 'deepseek', label: 'DeepSeek-V3' },
  { value: 'glm', label: 'GLM-4-Flash' },
  { value: 'kimi', label: 'Kimi-Latest' }
]

/**
 * 查询历史会话列表
 * @param {Object} query { projectId, keyword }
 */
export function listChatSessions(query) {
  return request({
    url: '/ai-assistant/chat/sessions',
    method: 'get',
    params: query
  })
}

/**
 * 新建对话会话
 * @param {Object} data { projectId, parseResultId, contextMode, modelCode, title }
 */
export function createChatSession(data) {
  return request({
    url: '/ai-assistant/chat/sessions',
    method: 'post',
    data: data
  })
}

/**
 * 重命名会话
 * @param {String} id 会话ID
 * @param {String} title 新标题
 */
export function renameChatSession(id, title) {
  return request({
    url: '/ai-assistant/chat/sessions/' + id,
    method: 'put',
    data: { title }
  })
}

/**
 * 删除会话（逻辑删除）
 * @param {String} id 会话ID
 */
export function deleteChatSession(id) {
  return request({
    url: '/ai-assistant/chat/sessions/' + id,
    method: 'delete'
  })
}

/**
 * 查询会话消息列表
 * @param {String} sessionId 会话ID
 */
export function getChatMessages(sessionId) {
  return request({
    url: '/ai-assistant/chat/sessions/' + sessionId + '/messages',
    method: 'get'
  })
}

/**
 * 中止 AI 生成任务
 * @param {String} taskId 流式任务ID
 */
export function stopChatGeneration(taskId) {
  return request({
    url: '/ai-assistant/chat/stop',
    method: 'post',
    data: { taskId }
  })
}
