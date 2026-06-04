/**
 * @description 数据统计模块 API
 * @author AI
 * @date 2026-06-03
 * @description 定义了与后端 BidStatController (/stat/**) 路径下所有接口的交互函数
 * @note 参数命名与后端Controller/VO严格一致，均使用驼峰命名
 */
import request from '@/utils/request' // 导入封装好的 axios 请求实例

// ============================================================
// Section: 项目全景看板接口
// 对应后端: BidStatController.getPanorama → GET /stat/panorama
// 入参: period(月/季/年,中文), deptId(部门ID,可选)
// 出参: PanoramaVO { statusDist[], winRate, budgetTotal, bidAmountTotal, avgAmount }
// ============================================================

/**
 * @description 获取项目全景看板数据
 * @summary 返回状态分布、中标率、预算总额、中标总额、平均单项金额
 * @interface GET /stat/panorama
 * @param {Object} params - 查询参数 { period: '月', deptId: 100 }
 * @returns {Promise<Object>} 后端 AjaxResult.data = PanoramaVO
 */
export function getPanorama(params) {
  // 发起 GET 请求获取全景看板数据
  return request({
    url: '/stat/panorama',
    method: 'get',
    params
  })
}

// ============================================================
// Section: 统计分析看板接口
// 对应后端: BidStatController 三个维度分析接口
// ============================================================

/**
 * @description 获取时间维度分析数据
 * @summary 按月/季/年返回项目数量趋势(countTrend)、中标率趋势(winRateTrend)、金额趋势(amountTrend)
 * @interface GET /stat/analysis/time
 * @param {Object} params - 查询参数 { period: '月', deptId: 100 }
 * @returns {Promise<Object>} 后端 AjaxResult.data = TimeAnalysisVO
 */
export function getTimeAnalysis(params) {
  // 发起 GET 请求获取时间维度分析数据
  return request({
    url: '/stat/analysis/time',
    method: 'get',
    params
  })
}

/**
 * @description 获取部门维度分析数据
 * @summary 返回各部门已中标/未中标数量(deptCountData)、各部门中标率(deptWinRateData)
 * @interface GET /stat/analysis/dept
 * @param {Object} params - 查询参数 { deptId: 100 }
 * @returns {Promise<Object>} 后端 AjaxResult.data = DeptAnalysisVO
 */
export function getDeptAnalysis(params) {
  // 发起 GET 请求获取部门维度分析数据
  return request({
    url: '/stat/analysis/dept',
    method: 'get',
    params
  })
}

/**
 * @description 获取金额维度分析数据
 * @summary 返回各金额区间项目分布(amountDistData)、各区间中标率(amountWinRateData)
 * @interface GET /stat/analysis/amount
 * @param {Object} params - 查询参数 { deptId: 100 }
 * @returns {Promise<Object>} 后端 AjaxResult.data = AmountAnalysisVO
 */
export function getAmountAnalysis(params) {
  // 发起 GET 请求获取金额维度分析数据
  return request({
    url: '/stat/analysis/amount',
    method: 'get',
    params
  })
}

// ============================================================
// Section: 数据导出接口
// 对应后端: BidStatController.exportData / getExportLogs
// ============================================================

/**
 * @description 执行数据导出
 * @summary 根据格式和筛选条件生成文件，同时写入导出记录
 * @interface POST /stat/export
 * @param {Object} data - 导出请求体 { format: 'Excel', timeRangeStart, timeRangeEnd, deptScope }
 * @returns {Promise<Object>} 后端 AjaxResult.data = 文件名(字符串)
 */
export function doExport(data) {
  // 发起 POST 请求执行导出
  return request({
    url: '/stat/export',
    method: 'post',
    data
  })
}

/**
 * @description 获取导出历史记录列表
 * @summary 按导出时间倒序返回记录，含操作人名称
 * @interface GET /stat/export/logs
 * @returns {Promise<Object>} 后端 AjaxResult.data = List<BidStatExportLog>
 */
export function getExportLogs() {
  // 发起 GET 请求获取导出历史记录
  return request({
    url: '/stat/export/logs',
    method: 'get'
  })
}
