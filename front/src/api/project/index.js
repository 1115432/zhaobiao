/**
 * 招投标项目管理 API 模块
 * 路径：/project/**
 * 当前后端接口尚未开发，所有接口使用 mock 数据
 */
import request from '@/utils/request'

// ============================================================
// 项目看板接口
// ============================================================

/**
 * 获取项目看板统计卡片数据
 * 接口：GET /project/board/stats
 * 返回：各状态项目数量 + 预警信息
 */
export function getBoardStats() {
  return request({
    url: '/project/board/stats',
    method: 'get'
  })
}

/**
 * 获取看板视图数据（按状态分组的项目卡片）
 * 接口：GET /project/board/kanban
 */
export function getBoardKanban() {
  return request({
    url: '/project/board/kanban',
    method: 'get'
  })
}

/**
 * 获取列表视图数据（分页项目列表）
 * 接口：GET /project/board/list
 * @param {Object} params - 可选 { status, pageNum, pageSize }
 */
export function getBoardList(params) {
  return request({
    url: '/project/board/list',
    method: 'get',
    params
  })
}

/**
 * 获取时间轴视图数据（项目时间跨度）
 * 接口：GET /project/board/timeline
 */
export function getBoardTimeline() {
  return request({
    url: '/project/board/timeline',
    method: 'get'
  })
}

// ============================================================
// 我的项目接口
// ============================================================

/**
 * 获取当前用户参与的项目列表
 * 接口：GET /project/mine/list
 * @param {Object} params - 可选 { name, status, startTime, endTime, manager, pageNum, pageSize }
 */
export function getMineList(params) {
  return request({
    url: '/project/mine/list',
    method: 'get',
    params
  })
}

/**
 * 获取项目详情
 * 接口：GET /project/{id}
 * @param {string|number} id - 项目ID
 */
export function getProjectDetail(id) {
  return request({
    url: `/project/${id}`,
    method: 'get'
  })
}

/**
 * 新建项目
 * 接口：POST /project
 * @param {Object} data - 项目信息
 */
export function createProject(data) {
  return request({
    url: '/project',
    method: 'post',
    data
  })
}

/**
 * 编辑项目基本信息
 * 接口：PUT /project/{id}
 * @param {string|number} id - 项目ID
 * @param {Object} data - 项目信息
 */
export function updateProject(id, data) {
  return request({
    url: `/project/${id}`,
    method: 'put',
    data
  })
}

/**
 * 变更项目状态
 * 接口：PUT /project/{id}/status
 * @param {string|number} id - 项目ID
 * @param {Object} data - { toStatus, reason }
 */
export function changeProjectStatus(id, data) {
  return request({
    url: `/project/${id}/status`,
    method: 'put',
    data
  })
}

// ============================================================
// 项目成员接口
// ============================================================

/**
 * 获取项目成员列表
 * 接口：GET /project/{id}/members
 * @param {string|number} id - 项目ID
 */
export function getProjectMembers(id) {
  return request({
    url: `/project/${id}/members`,
    method: 'get'
  })
}

/**
 * 添加项目成员
 * 接口：POST /project/{id}/members
 * @param {string|number} id - 项目ID
 * @param {Object} data - { userId, role }
 */
export function addProjectMember(id, data) {
  return request({
    url: `/project/${id}/members`,
    method: 'post',
    data
  })
}

/**
 * 移除项目成员
 * 接口：DELETE /project/{id}/members/{userId}
 * @param {string|number} id - 项目ID
 * @param {string|number} userId - 用户ID
 */
export function removeProjectMember(id, userId) {
  return request({
    url: `/project/${id}/members/${userId}`,
    method: 'delete'
  })
}

/**
 * 调整成员角色
 * 接口：PUT /project/{id}/members/{userId}/role
 * @param {string|number} id - 项目ID
 * @param {string|number} userId - 用户ID
 * @param {Object} data - { role }
 */
export function updateMemberRole(id, userId, data) {
  return request({
    url: `/project/${id}/members/${userId}/role`,
    method: 'put',
    data
  })
}

// ============================================================
// 项目里程碑接口
// ============================================================

/**
 * 获取项目里程碑列表
 * 接口：GET /project/{id}/milestones
 * @param {string|number} id - 项目ID
 */
export function getProjectMilestones(id) {
  return request({
    url: `/project/${id}/milestones`,
    method: 'get'
  })
}

/**
 * 新增里程碑
 * 接口：POST /project/{id}/milestones
 * @param {string|number} id - 项目ID
 * @param {Object} data - { name, planDate }
 */
export function addMilestone(id, data) {
  return request({
    url: `/project/${id}/milestones`,
    method: 'post',
    data
  })
}

/**
 * 更新里程碑状态（标记完成）
 * 接口：PUT /project/{id}/milestones/{milestoneId}
 * @param {string|number} id - 项目ID
 * @param {string|number} milestoneId - 里程碑ID
 * @param {Object} data - { status }
 */
export function updateMilestone(id, milestoneId, data) {
  return request({
    url: `/project/${id}/milestones/${milestoneId}`,
    method: 'put',
    data
  })
}

// ============================================================
// 项目待办 & 生命周期接口
// ============================================================

/**
 * 获取项目关联待办列表
 * 接口：GET /project/{id}/todos
 * @param {string|number} id - 项目ID
 */
export function getProjectTodos(id) {
  return request({
    url: `/project/${id}/todos`,
    method: 'get'
  })
}

/**
 * 获取项目生命周期记录
 * 接口：GET /project/{id}/lifecycle
 * @param {string|number} id - 项目ID
 */
export function getProjectLifecycle(id) {
  return request({
    url: `/project/${id}/lifecycle`,
    method: 'get'
  })
}
