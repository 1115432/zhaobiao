/**
 * @description 招投标项目管理模块 API
 * @author AI
 * @date 2026-05-29
 * @description 定义了与后端 /project/** 路径下所有接口的交互函数
 */
import request from '@/utils/request' // 导入封装好的 aioxs 请求实例

// ============================================================
// Section: 项目看板接口
// 对应页面: /project/board
// ============================================================

/**
 * @description 获取项目看板的统计卡片数据
 * @summary 该接口用于获取看板顶部的聚合数据，包括各状态项目数和里程碑预警数
 * @interface GET /project/board/stats
 * @returns {Promise<Object>} 返回一个包含统计数据的 Promise 对象
 */
export function getBoardStats() {
  // 发起 GET 请求获取看板统计数据
  return request({
    url: '/project/board/stats',
    method: 'get'
  })
}

/**
 * @description 获取看板视图的项目数据
 * @summary 数据按项目状态（进行中、已中标等）进行分组，用于看板视图的列展示
 * @interface GET /project/board/kanban
 * @returns {Promise<Object>} 返回按状态分组的项目列表
 */
export function getBoardKanban() {
  // 发起 GET 请求获取看板视图数据
  return request({
    url: '/project/board/kanban',
    method: 'get'
  })
}

/**
 * @description 获取列表视图的项目数据（支持分页）
 * @summary 用于看板页面的列表展示模式，支持按状态筛选和分页
 * @interface GET /project/board/list
 * @param {Object} params - 查询参数，例如 { status, pageNum, pageSize }
 * @returns {Promise<Object>} 返回分页格式的项目列表
 */
export function getBoardList(params) {
  // 发起 GET 请求获取列表视图数据，并传入查询参数
  return request({
    url: '/project/board/list',
    method: 'get',
    params
  })
}

/**
 * @description 获取时间轴视图的项目数据
 * @summary 用于 ECharts 甘特图，展示每个项目从创建到截止的时间跨度
 * @interface GET /project/board/timeline
 * @returns {Promise<Array>} 返回项目时间轴数据列表
 */
export function getBoardTimeline() {
  // 发起 GET 请求获取时间轴视图数据
  return request({
    url: '/project/board/timeline',
    method: 'get'
  })
}

// ============================================================
// Section: 我的项目接口
// 对应页面: /project/mine
// ============================================================

/**
 * @description 获取当前用户参与的项目列表（支持筛选和分页）
 * @summary 后端会根据当前登录用户权限进行数据过滤
 * @interface GET /project/mine/list
 * @param {Object} params - 查询参数，例如 { projectName, status, pageNum, pageSize }
 * @returns {Promise<Object>} 返回分页格式的项目列表
 */
export function getMineList(params) {
  // 发起 GET 请求获取我的项目列表，并传入查询参数
  return request({
    url: '/project/mine/list',
    method: 'get',
    params
  })
}

/**
 * @description 根据 ID 获取单个项目的详细信息
 * @summary 用于项目详情弹窗或抽屉
 * @interface GET /project/{id}
 * @param {string|number} id - 要查询的项目ID
 * @returns {Promise<Object>} 返回单个项目的完整信息
 */
export function getProjectDetail(id) {
  // 使用模板字符串拼接 URL
  return request({
    url: `/project/${id}`,
    method: 'get'
  })
}

/**
 * @description 创建一个新的招投标项目
 * @summary 提交项目核心信息，后端自动完成初始化（如生成编号、添加创建人等）
 * @interface POST /project
 * @param {Object} data - 项目表单数据
 * @returns {Promise<Object>} 返回操作结果，通常包含新项目的ID
 */
export function createProject(data) {
  // 发起 POST 请求创建项目
  return request({
    url: '/project',
    method: 'post',
    data
  })
}

/**
 * @description 根据 ID 更新一个已存在项目的基本信息
 * @interface PUT /project/{id}
 * @param {string|number} id - 要更新的项目ID
 * @param {Object} data - 需要更新的字段集合
 * @returns {Promise<Object>} 返回操作结果
 */
export function updateProject(id, data) {
  // 发起 PUT 请求更新项目
  return request({
    url: `/project/${id}`,
    method: 'put',
    data
  })
}

/**
 * @description 变更项目的生命周期状态
 * @summary 例如从“进行中”变更为“已中标”
 * @interface PUT /project/{id}/status
 * @param {string|number} id - 项目ID
 * @param {Object} data - 包含目标状态和变更原因的对象，例如 { toStatus: '已中标', reason: '已收到中标通知' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function changeProjectStatus(id, data) {
  // 发起 PUT 请求变更项目状态
  return request({
    url: `/project/${id}/status`,
    method: 'put',
    data
  })
}

// ============================================================
// Section: 项目成员管理接口
// ============================================================

/**
 * @description 获取指定项目的成员列表
 * @interface GET /project/{id}/members
 * @param {string|number} id - 项目ID
 * @returns {Promise<Array>} 返回成员列表
 */
export function getProjectMembers(id) {
  // 发起 GET 请求获取项目成员
  return request({
    url: `/project/${id}/members`,
    method: 'get'
  })
}

/**
 * @description 向指定项目添加一个新成员
 * @interface POST /project/{id}/members
 * @param {string|number} id - 项目ID
 * @param {Object} data - 包含用户ID和角色的对象，例如 { userId: 123, role: '投标专员' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function addProjectMember(id, data) {
  // 发起 POST 请求添加项目成员
  return request({
    url: `/project/${id}/members`,
    method: 'post',
    data
  })
}

/**
 * @description 从指定项目中移除一个成员
 * @interface DELETE /project/{id}/members/{userId}
 * @param {string|number} id - 项目ID
 * @param {string|number} userId - 要移除的用户ID
 * @returns {Promise<Object>} 返回操作结果
 */
export function removeProjectMember(id, userId) {
  // 发起 DELETE 请求移除项目成员
  return request({
    url: `/project/${id}/members/${userId}`,
    method: 'delete'
  })
}

/**
 * @description 调整项目中某个成员的角色
 * @interface PUT /project/{id}/members/{userId}/role
 * @param {string|number} id - 项目ID
 * @param {string|number} userId - 用户ID
 * @param {Object} data - 包含新角色的对象，例如 { role: '技术顾问' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function updateMemberRole(id, userId, data) {
  // 发起 PUT 请求调整成员角色
  return request({
    url: `/project/${id}/members/${userId}/role`,
    method: 'put',
    data
  })
}

// ============================================================
// Section: 项目里程碑管理接口
// ============================================================

/**
 * @description 获取指定项目的里程碑列表
 * @interface GET /project/{id}/milestones
 * @param {string|number} id - 项目ID
 * @returns {Promise<Array>} 返回里程碑列表
 */
export function getProjectMilestones(id) {
  // 发起 GET 请求获取里程碑列表
  return request({
    url: `/project/${id}/milestones`,
    method: 'get'
  })
}

/**
 * @description 为指定项目新增一个里程碑
 * @interface POST /project/{id}/milestones
 * @param {string|number} id - 项目ID
 * @param {Object} data - 包含里程碑名称和计划日期的对象，例如 { name: '完成投标', planDate: '2026-06-01' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function addMilestone(id, data) {
  // 发起 POST 请求新增里程碑
  return request({
    url: `/project/${id}/milestones`,
    method: 'post',
    data
  })
}

/**
 * @description 更新一个已存在的里程碑
 * @summary 主要用于标记里程碑为“已完成”
 * @interface PUT /project/{id}/milestones/{milestoneId}
 * @param {string|number} id - 项目ID
 * @param {string|number} milestoneId - 里程碑ID
 * @param {Object} data - 需要更新的字段，例如 { status: '已完成' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function updateMilestone(id, milestoneId, data) {
  // 发起 PUT 请求更新里程碑
  return request({
    url: `/project/${id}/milestones/${milestoneId}`,
    method: 'put',
    data
  })
}

// ============================================================
// Section: 项目待办 & 生命周期接口
// ============================================================

/**
 * @description 获取指定项目关联的当前用户的待办任务列表
 * @interface GET /project/{id}/todos
 * @param {string|number} id - 项目ID
 * @returns {Promise<Array>} 返回待办任务列表
 */
export function getProjectTodos(id) {
  // 发起 GET 请求获取项目待办
  return request({
    url: `/project/${id}/todos`,
    method: 'get'
  })
}

/**
 * @description 更新待办任务状态（切换完成/未完成）
 * @interface PUT /project/todos/{taskId}
 * @param {string|number} taskId - 待办ID
 * @param {Object} data - 包含状态的对象，例如 { status: 1 }
 * @returns {Promise<Object>} 返回操作结果
 */
export function updateTodoStatus(taskId, data) {
  return request({
    url: `/project/todos/${taskId}`,
    method: 'put',
    data
  })
}

/**
 * @description 新增项目待办任务
 * @interface POST /project/{id}/todos
 * @param {string|number} id - 项目ID
 * @param {Object} data - 待办数据，例如 { title: '完成投标文件', taskType: 'submit', dueTime: '2026-06-15 18:00:00' }
 * @returns {Promise<Object>} 返回操作结果
 */
export function createProjectTodo(id, data) {
  return request({
    url: `/project/${id}/todos`,
    method: 'post',
    data
  })
}

/**
 * @description 获取项目的全生命周期状态变更记录
 * @interface GET /project/{id}/lifecycle
 * @param {string|number} id - 项目ID
 * @returns {Promise<Array>} 返回生命周期记录列表
 */
export function getProjectLifecycle(id) {
  // 发起 GET 请求获取生命周期记录
  return request({
    url: `/project/${id}/lifecycle`,
    method: 'get'
  })
}
