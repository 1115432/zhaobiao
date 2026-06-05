/**
 * @description 知识库与成本管理 Mock 数据模块
 * @author AI
 * @date 2026-05-30
 * @description 当前后端接口尚未开发，前端使用 mock 数据驱动页面
 * 包含知识库、模板库、成本分析三个子模块的模拟数据
 */

// ============================================================
// Section: 枚举与常量
// ============================================================

/** 归档状态枚举 */
export const ARCHIVE_STATUS = ['中标', '未中标']

/** 归档状态对应的 Tag 类型 */
export const ARCHIVE_STATUS_TAG = {
  '中标': 'success',
  '未中标': 'danger'
}

/** 素材类型枚举 */
export const MATERIAL_TYPES = ['资质证书', '业绩证明', '人员简历', '其他']

/** 素材类型对应的 Tag 类型 */
export const MATERIAL_TYPE_TAG = {
  '资质证书': 'warning',
  '业绩证明': 'success',
  '人员简历': '',
  '其他': 'info'
}

/** 模板状态枚举 */
export const TEMPLATE_STATUS = ['启用', '停用']

/** 模板状态对应的 Tag 类型 */
export const TEMPLATE_STATUS_TAG = {
  '启用': 'success',
  '停用': 'info'
}

/** 模板类型枚举 */
export const TEMPLATE_TYPES = ['标准模板', '案例模板']

/** 模板类型对应的 Tag 类型 */
export const TEMPLATE_TYPE_TAG = {
  '标准模板': '',
  '案例模板': 'warning'
}

/** 行业列表 */
export const INDUSTRY_LIST = ['政府/公共服务', '医疗卫生', '金融', '制造业', '交通运输']

/** 行业分类列表（模板分类用） */
export const CATEGORY_LIST = ['政府/公共服务类', '医疗卫生类', '金融类', '制造业类', '交通运输类']

// ============================================================
// Section: 历史项目档案 Mock 数据（5条）
// ============================================================

/** 历史项目档案列表 */
export const mockArchives = [
  {
    id: 1,
    name: '深圳市政府信息化采购项目',
    code: 'SZ-2025-0312',
    status: '中标',
    leader: '张建国',
    amount: '¥1,258万',
    archiveDate: '2025-12-15',
    remark: '技术方案突出AI辅助决策与数据安全两大核心，综合评分88.5分排名第一成功中标。',
    files: ['招标文件.pdf', '投标文件.docx', '中标通知书.pdf']
  },
  {
    id: 2,
    name: '广州轨道交通系统升级项目',
    code: 'GZ-2024-1105',
    status: '未中标',
    leader: '李梅',
    amount: '¥3,100万',
    archiveDate: '2024-11-20',
    remark: '报价偏高，技术方案差异化不足，评分排名第三未能中标。建议后续加强报价策略。',
    files: ['招标文件.pdf', '投标文件.docx', '未中标通知.pdf']
  },
  {
    id: 3,
    name: '杭州智慧城市平台建设项目',
    code: 'HZ-2025-0628',
    status: '中标',
    leader: '王志强',
    amount: '¥2,860万',
    archiveDate: '2025-07-02',
    remark: '完整覆盖评分加分项，结合本地化数据支撑技术方案，评审得分91分排名第一。',
    files: ['招标文件.pdf', '投标文件.docx', '中标通知书.pdf']
  },
  {
    id: 4,
    name: '成都医疗信息系统集成项目',
    code: 'CD-2024-0815',
    status: '中标',
    leader: '陈华',
    amount: '¥980万',
    archiveDate: '2024-09-10',
    remark: '资质匹配完整，业绩证明充分，报价合理，医疗行业专项经验优势明显，评分85分成功中标。',
    files: ['招标文件.pdf', '投标文件.docx', '中标通知书.pdf']
  },
  {
    id: 5,
    name: '某制造集团MES升级项目',
    code: 'ZZ-2024-0603',
    status: '未中标',
    leader: '刘强',
    amount: '¥756万',
    archiveDate: '2024-07-15',
    remark: 'MES实施案例偏少，竞争对手有3个同类项目经验，评分差距较大。',
    files: ['招标文件.pdf', '投标文件.docx']
  }
]

// ============================================================
// Section: 案例库 Mock 数据（5条）
// ============================================================

/** 案例库列表 */
export const mockCases = [
  {
    id: 1,
    name: '深圳市政府信息化采购优秀案例',
    industry: '政府/公共服务',
    amount: '¥1,258万',
    entryDate: '2026-01-10',
    source: '深圳市政府信息化采购项目',
    highlight: '技术方案突出AI辅助决策与数据安全两大核心，综合评分88.5分排名第一。投标文件结构完整，技术响应覆盖率达100%。',
    files: ['投标文件.pdf', '中标通知书.pdf']
  },
  {
    id: 2,
    name: '杭州智慧城市平台高分案例',
    industry: '政府/公共服务',
    amount: '¥2,860万',
    entryDate: '2025-09-01',
    source: '杭州智慧城市平台建设项目',
    highlight: '评审得分91分，本地化数据支撑方案获评委高度认可，可作为政府类项目标杆案例。',
    files: ['投标文件.pdf', '中标通知书.pdf']
  },
  {
    id: 3,
    name: '成都医疗信息系统集成案例',
    industry: '医疗卫生',
    amount: '¥980万',
    entryDate: '2024-11-20',
    source: '成都医疗信息系统集成项目',
    highlight: '等保合规方案完善，HL7接口设计专业，医疗行业专项经验优势明显，可作为医疗类项目参考。',
    files: ['投标文件.pdf', '中标通知书.pdf']
  },
  {
    id: 4,
    name: '金融数据分析平台优秀案例',
    industry: '金融',
    amount: '¥2,100万',
    entryDate: '2025-03-15',
    source: '某银行数据分析平台项目',
    highlight: '基于93分中标项目整理，包含风控模型说明、实时计算架构、安全合规体系等核心章节，可直接引用复用。',
    files: ['投标文件.pdf', '中标通知书.pdf']
  },
  {
    id: 5,
    name: '新能源数据中心建设案例',
    industry: '制造业',
    amount: '¥8,650万',
    entryDate: '2026-05-20',
    source: '华东地区新能源数据中心建设',
    highlight: '大型基础设施类项目成功案例，技术方案与商务报价配合紧密，可作为能源类项目参考。',
    files: ['投标文件.pdf', '中标通知书.pdf']
  }
]

// ============================================================
// Section: 竞争对手库 Mock 数据（5条）
// ============================================================

/** 竞争对手列表 */
export const mockRivals = [
  {
    id: 1,
    name: '中软国际',
    industry: 'IT/科技',
    totalBids: 28,
    winBids: 12,
    updateDate: '2026-04-20',
    remark: '优势：政府项目经验丰富，资质齐全；劣势：报价偏高，技术方案创新不足。近期策略偏向低价竞标。'
  },
  {
    id: 2,
    name: '太极股份',
    industry: 'IT/科技',
    totalBids: 35,
    winBids: 18,
    updateDate: '2026-03-15',
    remark: '优势：央企背景，大型项目承接能力强；劣势：交付周期长，灵活性不足。重点关注政务云和大数据项目。'
  },
  {
    id: 3,
    name: '浪潮信息',
    industry: '大数据/AI',
    totalBids: 22,
    winBids: 9,
    updateDate: '2026-02-28',
    remark: '优势：硬件+软件一体化方案，自有服务器产品线；劣势：软件定制化能力偏弱。主要竞争领域为数据中心和智慧城市。'
  },
  {
    id: 4,
    name: '东软集团',
    industry: 'IT/科技',
    totalBids: 19,
    winBids: 7,
    updateDate: '2026-01-10',
    remark: '优势：医疗行业深耕多年，有成熟的HIS/LIS解决方案；劣势：非医疗领域竞争力一般。重点防守医疗信息化赛道。'
  },
  {
    id: 5,
    name: '金证科技',
    industry: '大数据/AI',
    totalBids: 15,
    winBids: 5,
    updateDate: '2025-12-20',
    remark: '优势：金融行业解决方案成熟；劣势：跨行业拓展能力弱。主要在银行、证券类项目中出现。'
  }
]

// ============================================================
// Section: 行业标准库 Mock 数据（5条）
// ============================================================

/** 行业标准列表 */
export const mockStandards = [
  {
    id: 1,
    name: '信息安全技术 网络安全等级保护基本要求',
    code: 'GB/T 22239-2019',
    version: '2019版',
    industry: 'IT/信息安全',
    entryDate: '2024-01-15',
    fileName: 'GB_T_22239-2019.pdf'
  },
  {
    id: 2,
    name: '信息技术 云计算服务安全能力要求',
    code: 'GB/T 31168-2023',
    version: '2023版',
    industry: '政府/IT',
    entryDate: '2024-06-20',
    fileName: 'GB_T_31168-2023.pdf'
  },
  {
    id: 3,
    name: '智慧城市 技术参考模型',
    code: 'GB/T 36622-2018',
    version: '2018版',
    industry: '电子政务',
    entryDate: '2023-09-10',
    fileName: 'GB_T_36622-2018.pdf'
  },
  {
    id: 4,
    name: '医院信息互联互通标准化成熟度测评',
    code: '国卫办规划函〔2020〕628号',
    version: '2020版',
    industry: '医疗卫生',
    entryDate: '2024-03-05',
    fileName: '医院互联互通测评2020.pdf'
  },
  {
    id: 5,
    name: '建筑工程施工质量验收统一标准',
    code: 'GB 50300-2013',
    version: '2013版',
    industry: '建筑工程',
    entryDate: '2023-05-18',
    fileName: 'GB_50300-2013.pdf'
  }
]

// ============================================================
// Section: 素材库 Mock 数据（5条）
// ============================================================

/** 素材列表 */
export const mockMaterials = [
  {
    id: 1,
    name: 'ISO 27001信息安全管理体系认证',
    type: '资质证书',
    expiryDate: '2027-06-30',
    uploadDate: '2024-07-15',
    status: '正常',
    remark: '公司级资质，覆盖全部业务线',
    fileName: 'ISO27001证书.pdf'
  },
  {
    id: 2,
    name: 'CMMI5级认证证书',
    type: '资质证书',
    expiryDate: '2026-12-31',
    uploadDate: '2024-01-10',
    status: '即将到期',
    remark: '半年内到期，需安排续期',
    fileName: 'CMMI5证书.pdf'
  },
  {
    id: 3,
    name: '深圳地铁三号线信号系统验收报告',
    type: '业绩证明',
    expiryDate: null,
    uploadDate: '2025-03-20',
    status: '正常',
    remark: '大型轨道交通项目业绩证明',
    fileName: '深圳地铁验收报告.pdf'
  },
  {
    id: 4,
    name: '张建国-高级项目经理简历',
    type: '人员简历',
    expiryDate: null,
    uploadDate: '2026-01-05',
    status: '正常',
    remark: 'PMP认证，15年项目管理经验',
    fileName: '张建国简历.docx'
  },
  {
    id: 5,
    name: '高新技术企业证书',
    type: '资质证书',
    expiryDate: '2026-08-15',
    uploadDate: '2023-09-01',
    status: '即将到期',
    remark: '3个月内到期，请尽快续期',
    fileName: '高新技术企业证书.pdf'
  }
]

// ============================================================
// Section: 模板库 Mock 数据（5条）
// ============================================================

/** 模板列表 */
export const mockTemplates = [
  {
    id: 1,
    name: '政府信息化项目投标通用模板',
    category: '政府/公共服务类',
    industry: '政府/公共服务',
    type: '标准模板',
    status: '启用',
    creator: '王志强',
    updateDate: '2026-03-15',
    desc: '适用于政府类信息化采购项目，包含技术方案、商务响应、人员配置等标准章节，已在多个政务项目中验证有效。',
    fileName: '政府信息化投标模板.docx'
  },
  {
    id: 2,
    name: '医疗信息系统集成投标模板',
    category: '医疗卫生类',
    industry: '医疗卫生',
    type: '标准模板',
    status: '启用',
    creator: '陈华',
    updateDate: '2026-01-20',
    desc: '专为医疗行业IT集成项目设计，包含等保合规、数据安全、HL7接口等专业章节，已成功支撑3个中标项目。',
    fileName: '医疗信息化投标模板.docx'
  },
  {
    id: 3,
    name: '金融数据分析平台优秀案例模板',
    category: '金融类',
    industry: '金融',
    type: '案例模板',
    status: '启用',
    creator: '张建国',
    updateDate: '2025-12-28',
    desc: '基于93分中标项目整理，包含风控模型说明、实时计算架构、安全合规体系等核心章节，可直接引用复用。',
    fileName: '金融数据平台案例模板.docx'
  },
  {
    id: 4,
    name: '制造业MES系统投标模板',
    category: '制造业类',
    industry: '制造业',
    type: '标准模板',
    status: '启用',
    creator: '刘强',
    updateDate: '2025-08-10',
    desc: '面向制造业MES/ERP系统建设，含生产流程建模、数据采集方案、系统集成架构等章节。',
    fileName: '制造业MES投标模板.docx'
  },
  {
    id: 5,
    name: '交通运输信息化投标模板',
    category: '交通运输类',
    industry: '交通运输',
    type: '标准模板',
    status: '停用',
    creator: '李梅',
    updateDate: '2024-11-05',
    desc: '适用于轨道交通、公路运输等交通信息化类投标项目，当前版本待更新。',
    fileName: '交通信息化投标模板.docx'
  }
]

/** 模板分类列表 */
export const mockCategories = [
  { id: 1, name: '政府/公共服务类', industry: '政府/公共服务', count: 2, createDate: '2024-01-10', desc: '适用于政府信息化、电子政务等公共服务类投标项目' },
  { id: 2, name: '医疗卫生类', industry: '医疗卫生', count: 1, createDate: '2024-03-05', desc: '适用于医疗信息化、医院管理系统等卫生行业投标项目' },
  { id: 3, name: '金融类', industry: '金融', count: 1, createDate: '2024-06-18', desc: '适用于银行、证券、保险等金融行业信息系统类投标项目' },
  { id: 4, name: '制造业类', industry: '制造业', count: 1, createDate: '2025-01-08', desc: '适用于制造业数字化升级、MES/ERP系统建设类投标项目' },
  { id: 5, name: '交通运输类', industry: '交通运输', count: 1, createDate: '2024-04-20', desc: '适用于轨道交通、公路运输等交通信息化类投标项目' }
]

// ============================================================
// Section: 成本分析 Mock 数据
// ============================================================

/** 工程量清单条目 */
export const mockBomItems = [
  { id: 1, name: '软件开发', unit: '项', qty: 1, price: 120, limit: 108 },
  { id: 2, name: '系统集成', unit: '项', qty: 1, price: 85, limit: 92 },
  { id: 3, name: '硬件采购', unit: '批', qty: 1, price: 68, limit: 65 },
  { id: 4, name: '项目管理与实施', unit: '项', qty: 1, price: 72, limit: 48 },
  { id: 5, name: '运维服务（一年期）', unit: '年', qty: 1, price: 35, limit: 38 },
  { id: 6, name: '培训与文档', unit: '项', qty: 1, price: 18.5, limit: 20 }
]

/** 预算限额 */
export const BUDGET_LIMIT = 450

/** 历史成本库数据 */
export const mockHistoryCosts = [
  {
    id: 1,
    name: '深圳市政府信息化采购项目',
    industry: '政府/公共服务',
    totalCost: 371,
    archiveDate: '2025-12-15',
    items: [
      { name: '软件开发', unit: '项', qty: 1, price: 108 },
      { name: '系统集成', unit: '项', qty: 1, price: 92 },
      { name: '硬件采购', unit: '批', qty: 1, price: 65 },
      { name: '项目管理与实施', unit: '项', qty: 1, price: 48 },
      { name: '运维服务（一年期）', unit: '年', qty: 1, price: 38 },
      { name: '培训与文档', unit: '项', qty: 1, price: 20 }
    ]
  },
  {
    id: 2,
    name: '杭州智慧城市平台建设项目',
    industry: '政府/公共服务',
    totalCost: 398,
    archiveDate: '2025-07-02',
    items: [
      { name: '软件开发', unit: '项', qty: 1, price: 118 },
      { name: '系统集成', unit: '项', qty: 1, price: 95 },
      { name: '硬件采购', unit: '批', qty: 1, price: 74 },
      { name: '项目管理与实施', unit: '项', qty: 1, price: 56 },
      { name: '运维服务（一年期）', unit: '年', qty: 1, price: 37 },
      { name: '培训与文档', unit: '项', qty: 1, price: 18 }
    ]
  },
  {
    id: 3,
    name: '成都医疗信息系统集成项目',
    industry: '医疗卫生',
    totalCost: 345,
    archiveDate: '2024-09-10',
    items: [
      { name: '软件开发', unit: '项', qty: 1, price: 105 },
      { name: '系统集成', unit: '项', qty: 1, price: 88 },
      { name: '硬件采购', unit: '批', qty: 1, price: 70 },
      { name: '项目管理与实施', unit: '项', qty: 1, price: 46 },
      { name: '运维服务（一年期）', unit: '年', qty: 1, price: 24 },
      { name: '培训与文档', unit: '项', qty: 1, price: 12 }
    ]
  },
  {
    id: 4,
    name: '某制造集团MES升级项目',
    industry: '制造业',
    totalCost: 332,
    archiveDate: '2024-07-15',
    items: [
      { name: '软件开发', unit: '项', qty: 1, price: 112 },
      { name: '系统集成', unit: '项', qty: 1, price: 90 },
      { name: '硬件采购', unit: '批', qty: 1, price: 63 },
      { name: '项目管理与实施', unit: '项', qty: 1, price: 40 },
      { name: '运维服务（一年期）', unit: '年', qty: 1, price: 19 },
      { name: '培训与文档', unit: '项', qty: 1, price: 8 }
    ]
  },
  {
    id: 5,
    name: '某银行数据分析平台项目',
    industry: '金融',
    totalCost: 412,
    archiveDate: '2025-10-20',
    items: [
      { name: '软件开发', unit: '项', qty: 1, price: 130 },
      { name: '系统集成', unit: '项', qty: 1, price: 102 },
      { name: '硬件采购', unit: '批', qty: 1, price: 78 },
      { name: '项目管理与实施', unit: '项', qty: 1, price: 62 },
      { name: '运维服务（一年期）', unit: '年', qty: 1, price: 28 },
      { name: '培训与文档', unit: '项', qty: 1, price: 12 }
    ]
  }
]

/** 成本对比历史均值数据 */
export const mockCompareHistoryAvg = [108, 92, 65, 48, 38, 20]

/** 项目列表（用于关联选择） */
export const mockProjectOptions = [
  '杭州智慧城市平台建设项目',
  '深圳市政府信息化采购项目',
  '成都医疗信息系统集成项目'
]
