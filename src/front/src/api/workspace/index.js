/**
 * 工作台 API 模块
 * 路径：/workspace/**
 * 对接后端 WorkspaceController，所有 mock 数据已移除
 */
import request from '@/utils/request'

// ============================================================
// 私有工具函数
// ============================================================

/**
 * 项目状态映射为 Element UI Tag 类型
 * @param {string} status - 项目状态文字
 * @returns {string} Tag type
 */
function getStatusType(status) {
  const map = {
    '进行中': 'primary',
    '投标准备': 'warning',
    '审批中': 'warning',
    '已中标': 'success',
    '方案制定': 'info',
    '已结束': 'info'
  }
  return map[status] || 'info'
}

/**
 * 计算截止日期距今剩余天数（负数表示已过期）
 * @param {string} deadline - yyyy-MM-dd HH:mm:ss 格式字符串
 * @returns {number}
 */
function computeDaysLeft(deadline) {
  if (!deadline) return 999
  const now = new Date()
  // 替换空格为 T 以兼容 Safari 日期解析
  const end = new Date(deadline.replace(' ', 'T'))
  return Math.ceil((end - now) / (1000 * 60 * 60 * 24))
}

/**
 * 根据剩余天数计算预警级别（≤5天 danger，其余 warning）
 * @param {number} daysLeft
 * @returns {string}
 */
function computeLevel(daysLeft) {
  return daysLeft <= 5 ? 'danger' : 'warning'
}

/**
 * 计算待办截止时间显示标签
 * @param {string} dueTime - yyyy-MM-dd HH:mm:ss 格式字符串
 * @returns {string}
 */
function computeDueLabel(dueTime) {
  if (!dueTime) return '无截止时间'
  const now = new Date()
  const due = new Date(dueTime.replace(' ', 'T'))
  const diffDays = Math.ceil((due - now) / (1000 * 60 * 60 * 24))
  if (diffDays < 0) return `超时${-diffDays}天`
  if (diffDays === 0) return '今日到期'
  return `${diffDays}天后到期`
}

/**
 * 判断待办是否紧急（今日到期或已超时）
 * @param {string} dueTime
 * @returns {boolean}
 */
function isUrgent(dueTime) {
  if (!dueTime) return false
  const due = new Date(dueTime.replace(' ', 'T'))
  const diffDays = Math.ceil((due - new Date()) / (1000 * 60 * 60 * 24))
  return diffDays <= 1
}

/**
 * 任务类型映射为中文标签
 * @param {string} taskType - approval/edit/check/submit
 * @returns {string}
 */
function getTodoTypeLabel(taskType) {
  const map = { approval: '待审批', edit: '待编辑', check: '待检查', submit: '待提交' }
  return map[taskType] || taskType
}

/**
 * 将后端日期时间截取为日期字符串（yyyy-MM-dd）
 * @param {string} datetime
 * @returns {string}
 */
function formatDate(datetime) {
  if (!datetime) return ''
  return String(datetime).substring(0, 10)
}

// ============================================================
// 对外导出 API 函数
// ============================================================

/**
 * 获取工作台统计概览（4个卡片数据）
 * 后端接口：GET /workspace/overview
 * 后端字段：activeProjects/pendingTodos/weekDeadlines/unreadMessages
 * 映射为前端字段：projectCount/todoCount/deadlineCount/unreadCount
 */
export function getWorkspaceOverview() {
  return request({
    url: '/workspace/overview',
    method: 'get'
  }).then(res => {
    // 将后端 Map key 映射为前端 StatCard 组件所需字段名
    const d = res.data || {}
    return {
      code: res.code,
      data: {
        projectCount: d.activeProjects || 0,
        todoCount: d.pendingTodos || 0,
        deadlineCount: d.weekDeadlines || 0,
        unreadCount: d.unreadMessages || 0
      }
    }
  })
}

/**
 * 获取当前用户参与的招投标项目列表
 * 后端接口：GET /workspace/projects（TableDataInfo 分页响应）
 * 支持 status 筛选；前端 ProjectTable 同时支持客户端筛选
 * @param {Object} params - 可选 { status }
 */
export function getWorkspaceProjects(params) {
  return request({
    url: '/workspace/projects',
    method: 'get',
    params: {
      // 仅传递非空的 status 参数
      status: params && params.status ? params.status : undefined,
      pageNum: 1,
      pageSize: 100
    }
  }).then(res => {
    // 后端返回 TableDataInfo，数据在 rows 字段；映射为组件所需字段
    const list = (res.rows || []).map(item => ({
      id: item.projectId,
      name: item.projectName,
      code: item.projectCode,
      owner: item.ownerOrg,
      status: item.status,
      // 根据状态文字计算 Element UI Tag 类型
      statusType: getStatusType(item.status),
      progress: item.progress || 0,
      deadline: formatDate(item.deadline),
      budget: item.budget != null ? String(item.budget) : '',
      type: item.projectType,
      remark: item.remark,
      // 后端暂无负责人姓名字段（仅有 projectManagerId），显示 ID 占位
      manager: item.projectManagerId ? `用户${item.projectManagerId}` : '—'
    }))
    return { code: res.code, data: list }
  })
}

/**
 * 获取当前用户待处理待办任务列表
 * 后端接口：GET /workspace/todos（AjaxResult，data 为 List<BidTodoTask>）
 * 后端字段：taskId/taskType/title/dueTime
 * 映射为前端字段：id/type/typeLabel/title/dueLabel/urgent
 */
export function getWorkspaceTodos() {
  return request({
    url: '/workspace/todos',
    method: 'get'
  }).then(res => {
    // 计算待办展示所需的衍生字段
    const list = (res.data || []).map(item => ({
      id: item.taskId,
      title: item.title,
      type: item.taskType,
      typeLabel: getTodoTypeLabel(item.taskType),
      // 后端暂无发起人姓名字段（仅有 sourceId），使用默认值
      from: '系统',
      dueLabel: computeDueLabel(item.dueTime),
      urgent: isUrgent(item.dueTime)
    }))
    return { code: res.code, data: list }
  })
}

/**
 * 获取当前用户截止预警项目列表
 * 后端接口：GET /workspace/deadline（AjaxResult，data 为 List<BidProject>）
 * 前端根据截止日期计算剩余天数与预警级别
 */
export function getWorkspaceDeadlines() {
  return request({
    url: '/workspace/deadline',
    method: 'get'
  }).then(res => {
    const list = (res.data || []).map(item => {
      const daysLeft = computeDaysLeft(item.deadline)
      return {
        id: item.projectId,
        name: item.projectName,
        // 后端暂无截止类型文字（如"投标文件截止提交"），使用统一默认值
        type: '投标截止日期',
        deadline: formatDate(item.deadline),
        daysLeft,
        level: computeLevel(daysLeft)
      }
    })
    return { code: res.code, data: list }
  })
}
