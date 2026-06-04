/**
 * 招投标项目管理模块 常量 & 字段映射工具
 * 从 @/mock/project.js 提取常量，新增后端→前端字段映射函数
 */

// ============================================================
// 项目状态枚举
// ============================================================

/** 项目状态列表 */
export const STATUS_LIST = ['进行中', '已中标', '未中标', '已放弃', '归档']

/** 状态对应的 Element UI Tag 类型 */
export const STATUS_TAG_MAP = {
  '进行中': 'primary',
  '已中标': 'success',
  '未中标': 'warning',
  '已放弃': 'info',
  '归档': 'info'
}

/** 状态对应的看板列颜色 class */
export const STATUS_KANBAN_CLASS = {
  '进行中': 'kcol-running',
  '已中标': 'kcol-won',
  '未中标': 'kcol-lost',
  '已放弃': 'kcol-abandoned',
  '归档': 'kcol-archive'
}

/** 优先级列表 */
export const PRIORITY_LIST = ['高', '中', '低']

/** 优先级对应的 Tag class */
export const PRIORITY_TAG_MAP = {
  '高': 'prio-high',
  '中': 'prio-mid',
  '低': 'prio-low'
}

/** 项目角色列表 */
export const ROLE_LIST = ['项目经理', '投标专员', '技术顾问', '财务']

/** 状态流转规则：key=当前状态, value=可流转到的状态列表 */
export const STATUS_TRANSITIONS = {
  '进行中': ['已放弃', '已中标', '未中标'],
  '已中标': ['归档'],
  '未中标': ['归档'],
  '已放弃': ['归档']
}

// ============================================================
// 日期格式化工具
// ============================================================

/** 提取日期部分 yyyy-MM-dd */
function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 10)
}

/** 提取日期时间到分钟 yyyy-MM-dd HH:mm */
function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return dateStr.substring(0, 16)
}

// ============================================================
// 后端实体 → 前端组件 字段映射
// ============================================================

/**
 * BidProject → 前端项目对象
 * projectId→id, projectName→name, projectCode→code,
 * ownerOrg→client, budget(BigDecimal)→budget(number),
 * projectManagerId→managerId/manager, createTime→createdTime,
 * deadline→deadline(仅日期), bidAmount→bidAmount
 */
export function mapProject(item) {
  return {
    id: item.projectId,
    name: item.projectName || '',
    code: item.projectCode || '',
    client: item.ownerOrg || '',
    status: item.status || '',
    progress: item.progress || 0,
    deadline: formatDate(item.deadline),
    budget: item.budget != null ? Number(item.budget) : 0,
    type: item.projectType || '',
    managerId: item.projectManagerId,
    manager: item.projectManagerId ? `用户${item.projectManagerId}` : '—',
    priority: item.priority || '中',
    description: item.description || '',
    bidAmount: item.bidAmount != null ? Number(item.bidAmount) : null,
    deptId: item.deptId,
    dept: '',
    stage: item.status || '',
    remark: item.remark || '',
    createdTime: item.createTime || '',
    // 子资源占位（看板/列表视图不含嵌入数据，需单独加载）
    members: [],
    milestones: [],
    todos: [],
    lifecycle: []
  }
}

/**
 * BidProjectMember → 前端成员对象
 * nickName→name, deptName→dept, 取昵称首字→avatar
 */
export function mapMember(item) {
  const name = item.nickName || item.userName || `用户${item.userId}`
  return {
    userId: item.userId,
    name: name,
    role: item.role || '',
    dept: item.deptName || '',
    avatar: name.charAt(0)
  }
}

/**
 * BidProjectMilestone → 前端里程碑对象
 * planDate→planDate(仅日期), completeTime→completeTime
 */
export function mapMilestone(item) {
  return {
    id: item.id,
    name: item.name || '',
    planDate: formatDate(item.planDate),
    status: item.status || '待完成',
    completeTime: item.completeTime || null,
    projectName: item.projectName || ''
  }
}

/**
 * BidTodoTask → 前端待办对象
 * taskId→id, title→text, status(0/1)→done(bool), dueTime→due(仅日期)
 */
export function mapTodo(item) {
  return {
    id: item.taskId,
    text: item.title || '',
    type: item.taskType || '',
    assignee: '',
    due: formatDate(item.dueTime),
    done: item.status === 1
  }
}

/**
 * BidProjectStatusLog → 前端生命周期对象
 * toStatus→event, operatorName+reason→detail, createTime→time
 * 根据 toStatus 推导 icon/bg
 */
export function mapLifecycle(item) {
  const iconMap = {
    '进行中': '📋',
    '已中标': '🏆',
    '未中标': '❌',
    '已放弃': '🚫',
    '归档': '📁'
  }
  const bgMap = {
    '进行中': '#e8f0fc',
    '已中标': '#f6ffed',
    '未中标': '#fff7e6',
    '已放弃': '#f5f5f5',
    '归档': '#f9f0ff'
  }
  const toStatus = item.toStatus || ''
  const operator = item.operatorName || `用户${item.operatorId || ''}`
  return {
    event: toStatus ? `状态变更为${toStatus}` : '项目创建',
    detail: item.reason ? `${operator}：${item.reason}` : `${operator} 操作`,
    time: formatDateTime(item.createTime),
    icon: iconMap[toStatus] || '📋',
    bg: bgMap[toStatus] || '#e8f0fc'
  }
}
