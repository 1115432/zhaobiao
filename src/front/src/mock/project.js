/**
 * 招投标项目管理 Mock 数据模块
 * 当前后端接口尚未开发，前端使用 mock 数据驱动页面
 * 包含5条模拟项目数据，覆盖所有状态：进行中/已中标/未中标/已放弃/归档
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

// ============================================================
// Mock 项目数据（5条）
// ============================================================

/** Mock 项目列表 */
export const mockProjects = [
  {
    id: 1,
    code: 'PRJ-2026-001',
    name: '城市轨道交通信号系统升级工程',
    client: '广州市地铁集团有限公司',
    budget: 4200,
    bidAmount: null,
    deadline: '2026-06-15',
    manager: '李明',
    managerId: 101,
    status: '进行中',
    priority: '高',
    dept: '交通事业部',
    deptId: 10,
    progress: 45,
    stage: '投标方案编制中',
    description: '广州地铁三号线信号系统整体升级改造，含ATS系统更换、联锁系统升级、车地通信改造等。',
    createdTime: '2026-04-10 09:30:00',
    members: [
      { userId: 101, name: '李明', role: '项目经理', dept: '交通事业部', avatar: '李' },
      { userId: 102, name: '周婷', role: '投标专员', dept: '交通事业部', avatar: '周' },
      { userId: 103, name: '陈立军', role: '技术顾问', dept: '技术中心', avatar: '陈' }
    ],
    milestones: [
      { id: 1, name: '项目创建', planDate: '2026-04-10', status: '已完成', completeTime: '2026-04-10 09:30:00' },
      { id: 2, name: '招标文件解析', planDate: '2026-04-12', status: '已完成', completeTime: '2026-04-12 14:00:00' },
      { id: 3, name: '技术方案评审', planDate: '2026-05-28', status: '待完成', completeTime: null },
      { id: 4, name: '成本核算提交', planDate: '2026-06-01', status: '待完成', completeTime: null },
      { id: 5, name: '投标文件截止', planDate: '2026-06-15', status: '待完成', completeTime: null }
    ],
    todos: [
      { id: 1, text: '完成技术方案初稿', assignee: '陈立军', due: '2026-05-28', done: false },
      { id: 2, text: '提交成本核算报告', assignee: '周婷', due: '2026-06-01', done: false },
      { id: 3, text: '确认投标文件格式', assignee: '李明', due: '2026-06-10', done: false }
    ],
    lifecycle: [
      { event: '项目创建', detail: '李明 创建了本项目', time: '2026-04-10 09:30', icon: '📋', bg: '#e8f0fc' },
      { event: '招标文件解析完成', detail: 'AI智能解析完成，识别关键条款32项', time: '2026-04-12 14:00', icon: '🤖', bg: '#e6f7ff' },
      { event: '团队组建', detail: '添加成员：周婷（投标专员）、陈立军（技术顾问）', time: '2026-04-15 10:20', icon: '👥', bg: '#f6ffed' }
    ]
  },
  {
    id: 2,
    code: 'PRJ-2026-002',
    name: '华东地区新能源数据中心建设',
    client: '国网华东分部',
    budget: 8800,
    bidAmount: 8650,
    deadline: '2026-04-30',
    manager: '王丽华',
    managerId: 201,
    status: '已中标',
    priority: '高',
    dept: '能源事业部',
    deptId: 20,
    progress: 100,
    stage: '已中标，待签约',
    description: '华东地区新能源数据中心建设，含机房、供电、冷却、网络等全套基础设施建设。',
    createdTime: '2026-02-18 11:00:00',
    members: [
      { userId: 201, name: '王丽华', role: '项目经理', dept: '能源事业部', avatar: '王' },
      { userId: 202, name: '钟国辉', role: '投标专员', dept: '能源事业部', avatar: '钟' },
      { userId: 203, name: '余嘉欣', role: '财务', dept: '财务部', avatar: '余' }
    ],
    milestones: [
      { id: 1, name: '项目创建', planDate: '2026-02-18', status: '已完成', completeTime: '2026-02-18 11:00:00' },
      { id: 2, name: '招标文件解析', planDate: '2026-02-20', status: '已完成', completeTime: '2026-02-20 16:00:00' },
      { id: 3, name: '投标文件提交', planDate: '2026-04-25', status: '已完成', completeTime: '2026-04-25 09:00:00' },
      { id: 4, name: '开标结果公示', planDate: '2026-04-30', status: '已完成', completeTime: '2026-04-30 15:00:00' },
      { id: 5, name: '中标确认归档', planDate: '2026-05-05', status: '已完成', completeTime: '2026-05-05 10:00:00' }
    ],
    todos: [
      { id: 1, text: '签订项目合同', assignee: '王丽华', due: '2026-05-20', done: false },
      { id: 2, text: '启动项目实施', assignee: '王丽华', due: '2026-06-01', done: false }
    ],
    lifecycle: [
      { event: '项目创建', detail: '王丽华 创建了本项目', time: '2026-02-18 11:00', icon: '📋', bg: '#e8f0fc' },
      { event: '投标文件提交', detail: '钟国辉 提交了投标文件', time: '2026-04-25 09:00', icon: '📤', bg: '#e6f7ff' },
      { event: '中标通知', detail: '中标金额：8650万元', time: '2026-04-30 15:00', icon: '🏆', bg: '#f6ffed' }
    ]
  },
  {
    id: 3,
    code: 'PRJ-2026-003',
    name: '市政污水处理厂三期扩建工程',
    client: '深圳市水务集团有限公司',
    budget: 3600,
    bidAmount: null,
    deadline: '2026-03-20',
    manager: '陈伟',
    managerId: 301,
    status: '未中标',
    priority: '中',
    dept: '环保事业部',
    deptId: 30,
    progress: 100,
    stage: '未中标，已复盘',
    description: '深圳龙华片区污水处理厂三期扩建，日处理量提升至20万吨，含工艺设备采购安装。',
    createdTime: '2026-01-25 14:20:00',
    members: [
      { userId: 301, name: '陈伟', role: '项目经理', dept: '环保事业部', avatar: '陈' },
      { userId: 302, name: '杨艳芳', role: '投标专员', dept: '环保事业部', avatar: '杨' }
    ],
    milestones: [
      { id: 1, name: '项目创建', planDate: '2026-01-25', status: '已完成', completeTime: '2026-01-25 14:20:00' },
      { id: 2, name: '投标文件提交', planDate: '2026-03-15', status: '已完成', completeTime: '2026-03-15 10:00:00' },
      { id: 3, name: '开标结果', planDate: '2026-03-20', status: '已完成', completeTime: '2026-03-20 14:00:00' },
      { id: 4, name: '失标复盘归档', planDate: '2026-03-25', status: '已完成', completeTime: '2026-03-25 16:00:00' }
    ],
    todos: [],
    lifecycle: [
      { event: '项目创建', detail: '陈伟 创建了本项目', time: '2026-01-25 14:20', icon: '📋', bg: '#e8f0fc' },
      { event: '投标文件提交', detail: '杨艳芳 提交了投标文件', time: '2026-03-15 10:00', icon: '📤', bg: '#e6f7ff' },
      { event: '未中标', detail: '失标原因：技术方案评分偏低', time: '2026-03-20 14:00', icon: '❌', bg: '#fff7e6' },
      { event: '复盘归档', detail: '已纳入知识库，记录失标原因', time: '2026-03-25 16:00', icon: '📁', bg: '#f9f0ff' }
    ]
  },
  {
    id: 4,
    code: 'PRJ-2026-004',
    name: '苏州智慧园区综合管理信息化平台',
    client: '苏州工业园区管理委员会',
    budget: 2100,
    bidAmount: null,
    deadline: '2026-07-10',
    manager: '张明',
    managerId: 401,
    status: '进行中',
    priority: '中',
    dept: '智慧城市事业部',
    deptId: 40,
    progress: 35,
    stage: 'AI解析完成，方案编制中',
    description: '苏州工业园区智慧化管理平台，含园区门禁、能耗监控、访客管理、应急指挥等模块。',
    createdTime: '2026-05-05 10:00:00',
    members: [
      { userId: 401, name: '张明', role: '项目经理', dept: '智慧城市事业部', avatar: '张' },
      { userId: 402, name: '谢晓丽', role: '投标专员', dept: '智慧城市事业部', avatar: '谢' },
      { userId: 403, name: '王磊', role: '技术顾问', dept: '技术中心', avatar: '王' }
    ],
    milestones: [
      { id: 1, name: '项目创建', planDate: '2026-05-05', status: '已完成', completeTime: '2026-05-05 10:00:00' },
      { id: 2, name: '招标文件上传', planDate: '2026-05-06', status: '已完成', completeTime: '2026-05-06 11:00:00' },
      { id: 3, name: 'AI解析完成', planDate: '2026-05-08', status: '已完成', completeTime: '2026-05-08 09:30:00' },
      { id: 4, name: '成本核算提交', planDate: '2026-05-20', status: '待完成', completeTime: null },
      { id: 5, name: '技术方案评审', planDate: '2026-05-28', status: '待完成', completeTime: null },
      { id: 6, name: '投标文件截止', planDate: '2026-07-10', status: '待完成', completeTime: null }
    ],
    todos: [
      { id: 1, text: '完成成本核算表', assignee: '谢晓丽', due: '2026-05-20', done: false },
      { id: 2, text: '技术方案内部评审', assignee: '王磊', due: '2026-05-28', done: false }
    ],
    lifecycle: [
      { event: '项目创建', detail: '张明 创建了本项目', time: '2026-05-05 10:00', icon: '📋', bg: '#e8f0fc' },
      { event: 'AI解析完成', detail: 'AI智能解析完成，识别关键条款28项', time: '2026-05-08 09:30', icon: '🤖', bg: '#e6f7ff' }
    ]
  },
  {
    id: 5,
    code: 'PRJ-2025-018',
    name: '新能源充电桩网络建设项目',
    client: '国家电网华南分公司',
    budget: 1800,
    bidAmount: null,
    deadline: '2025-12-31',
    manager: '赵阳',
    managerId: 501,
    status: '归档',
    priority: '低',
    dept: '能源事业部',
    deptId: 20,
    progress: 100,
    stage: '已归档入知识库',
    description: '国家电网华南区域充电桩网络建设，布点覆盖广州、深圳、佛山等市的高速公路服务区。',
    createdTime: '2025-11-10 08:45:00',
    members: [
      { userId: 501, name: '赵阳', role: '项目经理', dept: '能源事业部', avatar: '赵' },
      { userId: 502, name: '吴燕', role: '投标专员', dept: '能源事业部', avatar: '吴' }
    ],
    milestones: [
      { id: 1, name: '项目创建', planDate: '2025-11-10', status: '已完成', completeTime: '2025-11-10 08:45:00' },
      { id: 2, name: '投标文件提交', planDate: '2025-12-25', status: '已完成', completeTime: '2025-12-25 10:00:00' },
      { id: 3, name: '开标', planDate: '2025-12-31', status: '已完成', completeTime: '2025-12-31 14:00:00' },
      { id: 4, name: '结果归档', planDate: '2026-01-05', status: '已完成', completeTime: '2026-01-05 09:00:00' }
    ],
    todos: [],
    lifecycle: [
      { event: '项目创建', detail: '赵阳 创建了本项目', time: '2025-11-10 08:45', icon: '📋', bg: '#e8f0fc' },
      { event: '投标文件提交', detail: '吴燕 提交了投标文件', time: '2025-12-25 10:00', icon: '📤', bg: '#e6f7ff' },
      { event: '项目归档', detail: '已归档入知识库', time: '2026-01-05 09:00', icon: '📁', bg: '#f9f0ff' }
    ]
  }
]

// ============================================================
// Mock 统计数据
// ============================================================

/** 根据项目列表计算统计卡片数据 */
export function computeStats(projects) {
  const total = projects.length
  const running = projects.filter(p => p.status === '进行中').length
  const won = projects.filter(p => p.status === '已中标').length
  const lost = projects.filter(p => p.status === '未中标').length
  const abandoned = projects.filter(p => p.status === '已放弃').length
  const archived = projects.filter(p => p.status === '归档').length
  return { total, running, won, lost, abandoned, archived }
}

/** 计算预警信息 */
export function computeWarnings(projects) {
  let upcoming = 0
  let overdue = 0
  projects.forEach(p => {
    p.milestones.forEach(m => {
      if (m.status === '待完成') {
        const daysLeft = Math.ceil((new Date(m.planDate) - new Date()) / (1000 * 60 * 60 * 24))
        if (daysLeft < 0) overdue++
        else if (daysLeft <= 7) upcoming++
      }
    })
  })
  return { upcoming, overdue }
}

/** 按状态分组项目（看板视图） */
export function groupByStatus(projects) {
  const groups = {}
  STATUS_LIST.forEach(s => {
    groups[s] = projects.filter(p => p.status === s)
  })
  return groups
}

/** 生成时间轴数据 */
export function computeTimeline(projects) {
  return projects.map(p => ({
    id: p.id,
    name: p.name,
    status: p.status,
    startTime: p.createdTime.substring(0, 10),
    endTime: p.deadline,
    budget: p.budget
  }))
}
