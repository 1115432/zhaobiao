/**
 * @description 招标文件解析 Mock 数据模块
 * @description 后端解析接口尚未开发，前端使用本地 mock 驱动页面交互
 */

/** 默认已挂载知识库名称（与 HTML 原型及 RAG mock 对齐） */
export const DEFAULT_MOUNTED_LIBS = ['招投标法规知识库', '智慧城市项目知识库']

/** localStorage 键名：项目已挂载知识库列表 */
export const KB_MOUNTED_STORAGE_KEY = 'kb_mounted_libs'

/**
 * 读取已挂载知识库列表
 * @returns {string[]} 知识库名称数组
 */
export function getMountedLibs() {
  try {
    const raw = localStorage.getItem(KB_MOUNTED_STORAGE_KEY)
    if (raw) {
      const list = JSON.parse(raw)
      if (Array.isArray(list) && list.length) return list
    }
  } catch (e) {
    /* 解析失败时使用默认值 */
  }
  return [...DEFAULT_MOUNTED_LIBS]
}

/** 5 条招标文件解析记录（覆盖四种状态） */
export const mockParseFiles = [
  {
    id: '321900100000000001',
    projectId: '317548345614094336',
    fileName: '某市政道路改造工程（一期）招标文件.pdf',
    fileUrl: '/uploads/mock/bid_road_v1.pdf',
    parseStatus: 'parsed',
    createTime: '2026-05-26 09:15'
  },
  {
    id: '321900100000000002',
    projectId: '317548345614094336',
    fileName: '智慧园区综合管理系统采购招标文件.docx',
    fileUrl: '/uploads/mock/bid_park.docx',
    parseStatus: 'parsed',
    createTime: '2026-05-25 14:32'
  },
  {
    id: '321900100000000003',
    projectId: '317548345614094336',
    fileName: '污水处理厂扩建工程招标文件.pdf',
    fileUrl: '/uploads/mock/bid_sewage.pdf',
    parseStatus: 'parsing',
    createTime: '2026-05-26 16:08'
  },
  {
    id: '321900100000000004',
    projectId: '317548345614094336',
    fileName: '某医院信息化系统升级招标文件.docx',
    fileUrl: '/uploads/mock/bid_hospital.docx',
    parseStatus: '',
    createTime: '2026-05-26 16:20'
  },
  {
    id: '321900100000000005',
    projectId: '317548345614094336',
    fileName: '办公楼装修工程招标文件（加密）.pdf',
    fileUrl: '/uploads/mock/bid_office_fail.pdf',
    parseStatus: 'failed',
    createTime: '2026-05-24 11:05'
  }
]

/** 解析详情：按文件 ID 索引 */
const mockParseDetails = {
  '321900100000000001': {
    id: '321900100000000001',
    projectId: '317548345614094336',
    projectSummary: '某市政道路改造工程（一期）',
    qualificationReq: JSON.stringify({ level: '市政公用工程施工总承包一级及以上' }),
    scoringCriteria: JSON.stringify({
      '商务标（报价）': 40,
      '技术标（施工方案）': 30,
      '企业类似业绩': 10,
      '项目班子综合': 10,
      '企业信用等级': 5,
      '绿色施工方案': 3,
      'BIM应用方案': 2
    }),
    commercialTerms: JSON.stringify({ budget: '3,200万元', deadline: '2026-06-15' }),
    scheduleReq: JSON.stringify({ duration: '18个月' }),
    rawAiResponse: JSON.stringify({
      bidNo: 'SZGC-2026-0524-001',
      budget: '3,200万元',
      deadline: '2026-06-15',
      duration: '18个月',
      evaluation: '综合评分法',
      riskItems: [
        { level: 'high', content: '投标保证金须在截止前到账，逾期视为无效投标', source: '第二章 §2.3' },
        { level: 'high', content: '工期超出招标文件要求视为实质性偏离，可能导致废标', source: '第三章 §3.5' },
        { level: 'medium', content: '项目经理须具备一级建造师（市政）注册证书', source: '第三章 §3.2' },
        { level: 'low', content: '绿色施工方案为建议性加分条款', source: '评分标准' }
      ],
      compareProjects: [
        { name: '某快速路改造工程', similarity: 86 },
        { name: '市政管网综合改造', similarity: 72 },
        { name: '道路拓宽工程', similarity: 65 }
      ]
    })
  },
  '321900100000000002': {
    id: '321900100000000002',
    projectId: '317548345614094336',
    projectSummary: '智慧园区综合管理系统采购',
    qualificationReq: JSON.stringify({ level: '软件企业认定证书 + CMMI3 及以上' }),
    scoringCriteria: JSON.stringify({
      '技术方案': 35,
      '商务报价': 30,
      '企业业绩': 15,
      '项目团队': 12,
      '售后服务': 8
    }),
    commercialTerms: JSON.stringify({ budget: '1,860万元', deadline: '2026-06-20' }),
    scheduleReq: JSON.stringify({ duration: '12个月' }),
    rawAiResponse: JSON.stringify({
      bidNo: 'ZHYQ-2026-0520-003',
      budget: '1,860万元',
      deadline: '2026-06-20',
      duration: '12个月',
      evaluation: '综合评分法',
      riskItems: [
        { level: 'medium', content: '须承诺核心模块源代码交付', source: '第四章 §4.1' },
        { level: 'low', content: '演示环节须现场进行', source: '评标办法' }
      ],
      compareProjects: [
        { name: '智慧校园管理平台', similarity: 78 },
        { name: '园区物联网项目', similarity: 70 }
      ]
    })
  }
}

/** 内存中的可变文件列表（支持上传追加） */
let runtimeFileList = JSON.parse(JSON.stringify(mockParseFiles))

/**
 * 模拟列表接口 GET /ai-assistant/parse/list
 * @param {Object} query 查询参数
 * @returns {Promise<{rows: Array, total: number}>}
 */
export function mockListParseFiles(query = {}) {
  let rows = [...runtimeFileList]
  if (query.projectId) {
    rows = rows.filter(r => r.projectId === query.projectId)
  }
  return Promise.resolve({ rows, total: rows.length })
}

/**
 * 模拟详情接口 GET /ai-assistant/parse/{id}
 * @param {string} id 解析记录 ID
 * @returns {Promise<{data: Object|null}>}
 */
export function mockGetParseResult(id) {
  const data = mockParseDetails[id] || null
  return Promise.resolve({ data })
}

/**
 * 模拟启动解析 POST /ai-assistant/parse
 * @param {Object} data 新增解析记录
 * @returns {Promise<{data: Object}>}
 */
export function mockStartParse(data) {
  const newId = '32190010000000' + String(runtimeFileList.length + 1).padStart(4, '0')
  const record = {
    id: newId,
    projectId: data.projectId || '317548345614094336',
    fileName: data.fileName || '上传招标文件.pdf',
    fileUrl: data.fileUrl || '/uploads/mock/new.pdf',
    parseStatus: data.parseStatus || 'parsing',
    createTime: new Date().toISOString().slice(0, 16).replace('T', ' ')
  }
  runtimeFileList.unshift(record)
  return Promise.resolve({ data: record })
}

/**
 * 模拟更新解析状态 PUT /ai-assistant/parse/{id}/status
 * @param {string} id 记录 ID
 * @param {string} parseStatus 新状态
 * @returns {Promise<{data: Object}>}
 */
export function mockUpdateParseStatus(id, parseStatus) {
  const item = runtimeFileList.find(f => f.id === id)
  if (item) {
    item.parseStatus = parseStatus
    if (parseStatus === 'parsed' && !mockParseDetails[id]) {
      mockParseDetails[id] = {
        id,
        projectId: item.projectId,
        projectSummary: item.fileName.replace(/\.[^.]+$/, ''),
        qualificationReq: JSON.stringify({ level: '待人工补充' }),
        scoringCriteria: JSON.stringify({ '综合评分': 100 }),
        commercialTerms: JSON.stringify({ budget: '待定', deadline: '待定' }),
        scheduleReq: JSON.stringify({ duration: '待定' }),
        rawAiResponse: JSON.stringify({
          bidNo: 'AUTO-' + id.slice(-6),
          budget: '待定',
          deadline: '待定',
          duration: '待定',
          evaluation: '综合评分法',
          riskItems: [],
          compareProjects: []
        })
      }
    }
  }
  return Promise.resolve({ data: item })
}
