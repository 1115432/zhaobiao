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
 * 更新检查状态（通过更新检查报告实现）
 * @param {String} id 报告ID
 * @param {String} checkStatus 检查状态
 */
export function updateCheckStatus(id, checkStatus) {
  return request({
    url: '/ai-assistant/check',
    method: 'put',
    data: { id, checkStatus }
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
