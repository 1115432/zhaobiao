/**
 * 消息与待办 API 模块
 * 路径：/message/**
 * 对接后端 MessageController，所有 mock 数据已移除
 */
import request from '@/utils/request'

// ============================================================
// 类型映射常量
// ============================================================

/**
 * 后端消息类型 → 前端 Tab key 映射
 * 后端：approval / approval_result / deadline / collab / system
 * 前端：approval / warning / collab / system
 * （approval_result 合并到 approval Tab；deadline 对应 warning Tab）
 */
const BACKEND_TO_FRONTEND_TYPE = {
  approval: 'approval',
  approval_result: 'approval',
  deadline: 'warning',
  collab: 'collab',
  system: 'system'
}

/**
 * 前端 Tab key → 后端 messageType 参数映射
 * （用于 markAllRead 时将前端 Tab key 转换为后端过滤参数）
 */
const FRONTEND_TO_BACKEND_TYPE = {
  approval: 'approval',
  warning: 'deadline',
  collab: 'collab',
  system: 'system'
}

// ============================================================
// 私有工具函数
// ============================================================

/**
 * 从 HTML 正文提取纯文本摘要（最多60字符），用于消息列表预览
 * 后端无 preview 字段，由前端从 content 动态提取
 * @param {string} html - HTML 字符串
 * @returns {string}
 */
function stripHtmlForPreview(html) {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim().slice(0, 60)
}

/**
 * 将后端时间字符串（yyyy-MM-dd HH:mm:ss）转换为相对时间（如"2小时前"）
 * 后端无 time 字段，由前端根据 createTime 计算
 * @param {string} createTime
 * @returns {string}
 */
function formatRelativeTime(createTime) {
  if (!createTime) return ''
  const now = new Date()
  const created = new Date(createTime.replace(' ', 'T'))
  const diffMs = now - created
  const diffMinutes = Math.floor(diffMs / (1000 * 60))
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
  const diffDays = Math.floor(diffHours / 24)
  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  return createTime.substring(0, 10)
}

/**
 * 根据后端消息类型推断操作按钮文字
 * 后端无 actionLabel 字段，前端根据 messageType 推断
 * @param {string} messageType
 * @returns {string|null}
 */
function getActionLabel(messageType) {
  const map = {
    approval: '前往审批',
    approval_result: '查看文件',
    deadline: '进入项目',
    collab: '进入协同编辑',
    system: null
  }
  return map[messageType] !== undefined ? map[messageType] : null
}

/**
 * 根据后端消息类型推断操作跳转类型（供 MessageDetail 使用）
 * @param {string} messageType
 * @returns {string|null}
 */
function getActionType(messageType) {
  const map = {
    approval: 'approval',
    approval_result: 'view',
    deadline: 'project',
    collab: 'collab',
    system: null
  }
  return map[messageType] !== undefined ? map[messageType] : null
}

/**
 * 将后端 BidUserMessage 对象映射为前端消息组件所需格式
 * 字段映射：messageId→id, messageType→type, isRead→read,
 *          content→preview（提取摘要）, createTime→time/fullTime
 * @param {Object} item - 后端 BidUserMessage 实体
 * @returns {Object}
 */
function mapMessage(item) {
  return {
    id: item.messageId,
    // 映射类型：deadline→warning, approval_result→approval
    type: BACKEND_TO_FRONTEND_TYPE[item.messageType] || item.messageType,
    // isRead 为整数（0/1），转换为 boolean
    read: item.isRead === 1,
    title: item.title,
    // 后端无 preview 字段，从 content HTML 中提取纯文本摘要
    preview: stripHtmlForPreview(item.content),
    sender: item.sender || '',
    // 相对时间（如"2小时前"）
    time: formatRelativeTime(item.createTime),
    // 精确到分钟的格式化时间（用于详情头部）
    fullTime: item.createTime ? item.createTime.substring(0, 16) : '',
    content: item.content || '',
    // 后端无操作按钮字段，根据 messageType 推断
    actionLabel: getActionLabel(item.messageType),
    actionType: getActionType(item.messageType),
    // 来源业务ID和类型，用于操作按钮跳转
    sourceId: item.sourceId || null,
    sourceType: item.sourceType || null
  }
}

// ============================================================
// 对外导出 API 函数
// ============================================================

/**
 * 获取当前用户全量消息列表（前端 Tab 切换时客户端过滤）
 * 后端接口：GET /message/list（TableDataInfo 分页响应，数据在 rows 字段）
 * 参数：pageSize=200 确保一次加载足够数量用于客户端分类
 * @param {Object} params - 暂未使用，保留兼容性
 */
export function getMessageList(params) {
  return request({
    url: '/message/list',
    method: 'get',
    params: {
      pageNum: 1,
      pageSize: 200
    }
  }).then(res => {
    // TableDataInfo 数据在 rows 字段；转换为前端组件格式
    const list = (res.rows || []).map(mapMessage)
    return { code: res.code, data: list }
  })
}

/**
 * 标记单条消息为已读
 * 后端接口：PUT /message/{id}/read
 * 后端内部校验消息归属，防止越权操作
 * @param {number} id - 消息 ID（对应后端 messageId）
 */
export function markMessageRead(id) {
  // 防御：id 为空时不发送请求，避免生成 /message/null/read 无效 URL
  if (!id) return Promise.resolve({ code: 200 })
  return request({
    url: `/message/${id}/read`,
    method: 'put'
  })
}

/**
 * 批量标记消息为已读（当前 Tab 范围）
 * 后端接口：PUT /message/readAll?type={type}
 * 类型映射：'all'→不传 type，'warning'→'deadline'，其他直传
 * 注意：'approval' Tab 仅能标记 approval 类型消息已读，
 *       approval_result 类消息需单独处理（后端限制）
 * @param {string} type - 前端 Tab key（all/approval/warning/collab/system）
 */
export function markAllRead(type) {
  // 'all' Tab 不传 type，后端标记该用户全部未读消息
  const backendType = (type && type !== 'all')
    ? (FRONTEND_TO_BACKEND_TYPE[type] || type)
    : undefined
  const primary = request({
    url: '/message/readAll',
    method: 'put',
    params: backendType ? { type: backendType } : {}
  })
  // approval Tab 同时包含 approval_result 类型消息，需额外标记
  if (type === 'approval') {
    return Promise.all([primary, request({ url: '/message/readAll', method: 'put', params: { type: 'approval_result' } })])
  }
  return primary
}

/**
 * 获取当前用户各消息类型未读数统计（用于 Tab 角标显示）
 * 后端接口：GET /message/unread
 * 后端 key：approval / approval_result / deadline / collab / system
 * 映射为前端 key：all / approval / warning / collab / system
 * approval_result 合并入 approval；deadline 映射为 warning
 */
export function getUnreadCounts() {
  return request({
    url: '/message/unread',
    method: 'get'
  }).then(res => {
    const d = res.data || {}
    // approval_result 消息归入 approval Tab，deadline 归入 warning Tab
    const approval = (d.approval || 0) + (d.approval_result || 0)
    const warning = d.deadline || 0
    const collab = d.collab || 0
    const system = d.system || 0
    const all = approval + warning + collab + system
    return {
      code: res.code,
      data: { all, approval, warning, collab, system }
    }
  })
}
