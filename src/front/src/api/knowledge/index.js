/**
 * 知识库与成本管理模块 API
 * 对接后端 KnowledgeController(/knowledge) 和 TemplateController(/knowledge/template)
 * 成本分析模块暂无后端Controller，保留mock数据
 */
import request from '@/utils/request'

// ============================================================
// Section: 知识条目接口（统一走 /knowledge/items，通过 itemType 区分）
// 后端 Controller: KnowledgeController
// ============================================================

/** 获取知识条目列表（支持分页和筛选，itemType区分档案/案例/标准/素材） */
export function listKnowledgeItems(params) {
  return request({ url: '/knowledge/items', method: 'get', params })
}

/** 获取知识条目详情 */
export function getKnowledgeItem(id) {
  return request({ url: `/knowledge/items/${id}`, method: 'get' })
}

/** 新增知识条目（案例入库、标准上传、素材新增均走此接口） */
export function createKnowledgeItem(data) {
  return request({ url: '/knowledge/items', method: 'post', data })
}

/** 编辑知识条目 */
export function updateKnowledgeItem(id, data) {
  return request({ url: `/knowledge/items/${id}`, method: 'put', data })
}

/** 删除知识条目 */
export function deleteKnowledgeItem(id) {
  return request({ url: `/knowledge/items/${id}`, method: 'delete' })
}

/** 引用知识条目（回写refCount） */
export function referenceKnowledgeItem(id, data) {
  return request({ url: `/knowledge/items/${id}/reference`, method: 'post', data })
}

/** 知识库关键词检索（跨类型全文搜索） */
export function searchKnowledge(params) {
  return request({ url: '/knowledge/search', method: 'get', params })
}

// ============================================================
// Section: 竞争对手接口
// 后端 Controller: KnowledgeController (/knowledge/competitors)
// ============================================================

/** 获取竞争对手列表（支持分页） */
export function listCompetitors(params) {
  return request({ url: '/knowledge/competitors', method: 'get', params })
}

/** 获取竞争对手详情 */
export function getCompetitor(id) {
  return request({ url: `/knowledge/competitors/${id}`, method: 'get' })
}

/** 新增竞争对手 */
export function createCompetitor(data) {
  return request({ url: '/knowledge/competitors', method: 'post', data })
}

/** 编辑竞争对手 */
export function updateCompetitor(id, data) {
  return request({ url: `/knowledge/competitors/${id}`, method: 'put', data })
}

/** 删除竞争对手 */
export function deleteCompetitor(id) {
  return request({ url: `/knowledge/competitors/${id}`, method: 'delete' })
}

/** 新增竞争对手投标记录 */
export function createCompetitorBidRecord(competitorId, data) {
  return request({ url: `/knowledge/competitors/${competitorId}/bid-records`, method: 'post', data })
}

/** 获取竞争对手投标记录列表 */
export function listCompetitorBidRecords(competitorId) {
  return request({ url: `/knowledge/competitors/${competitorId}/bid-records`, method: 'get' })
}

// ============================================================
// Section: 模板库接口
// 后端 Controller: TemplateController (/knowledge/template)
// ============================================================

/** 获取模板列表（支持分页和筛选） */
export function listTemplates(params) {
  return request({ url: '/knowledge/template/list', method: 'get', params })
}

/** 获取模板详情 */
export function getTemplate(id) {
  return request({ url: `/knowledge/template/${id}`, method: 'get' })
}

/** 新增模板 */
export function createTemplate(data) {
  return request({ url: '/knowledge/template', method: 'post', data })
}

/** 编辑模板 */
export function updateTemplate(id, data) {
  return request({ url: `/knowledge/template/${id}`, method: 'put', data })
}

/** 切换模板启用/停用状态 */
export function changeTemplateStatus(id, data) {
  return request({ url: `/knowledge/template/${id}/status`, method: 'put', data })
}

/** 引用模板（生成副本，需传projectId和copyName） */
export function referenceTemplate(id, data) {
  return request({ url: `/knowledge/template/${id}/reference`, method: 'post', data })
}

/** 获取模板分类列表 */
export function listCategories(params) {
  return request({ url: '/knowledge/template/categories', method: 'get', params })
}

/** 新增模板分类 */
export function createCategory(data) {
  return request({ url: '/knowledge/template/categories', method: 'post', data })
}

/** 编辑模板分类 */
export function updateCategory(id, data) {
  return request({ url: `/knowledge/template/categories/${id}`, method: 'put', data })
}

/** 删除模板分类 */
export function deleteCategory(id) {
  return request({ url: `/knowledge/template/categories/${id}`, method: 'delete' })
}

// ============================================================
// Section: 成本分析接口（暂无后端Controller，保留mock调用路径）
// 待后续成本分析模块后端开发完成后对接
// ============================================================

/** 获取工程量清单数据 */
export function getBomList(params) {
  return request({ url: '/knowledge/cost/bom/list', method: 'get', params })
}

/** 新增工程量清单条目 */
export function addBomItem(data) {
  return request({ url: '/knowledge/cost/bom', method: 'post', data })
}

/** 更新工程量清单条目 */
export function updateBomItem(id, data) {
  return request({ url: `/knowledge/cost/bom/${id}`, method: 'put', data })
}

/** 删除工程量清单条目 */
export function deleteBomItem(id) {
  return request({ url: `/knowledge/cost/bom/${id}`, method: 'delete' })
}

/** 导出工程量清单 */
export function exportBom(params) {
  return request({ url: '/knowledge/cost/bom/export', method: 'get', params, responseType: 'blob' })
}

/** 获取历史成本库列表 */
export function getHistoryCostList(params) {
  return request({ url: '/knowledge/cost/history/list', method: 'get', params })
}

/** 获取历史成本详情 */
export function getHistoryCostDetail(id) {
  return request({ url: `/knowledge/cost/history/${id}`, method: 'get' })
}

/** 获取成本对比分析数据 */
export function getCompareData(params) {
  return request({ url: '/knowledge/cost/compare', method: 'get', params })
}

/** 生成成本报告 */
export function generateReport(params) {
  return request({ url: '/knowledge/cost/report/generate', method: 'post', params })
}

/** 导出成本报告 */
export function exportReport(params) {
  return request({ url: '/knowledge/cost/report/export', method: 'get', params, responseType: 'blob' })
}
