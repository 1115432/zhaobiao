/**
 * 企业信息模块 - Mock数据
 * 用于前端静态开发阶段，后端接口开发完成后替换为真实API
 */

/** 企业基本信息Mock数据 */
export const enterpriseInfo = {
  id: 1,
  logo: '',
  fullName: '北京智联建设工程有限公司',
  creditCode: '91110105MA0GFXX9X1',
  regAddress: '北京市朝阳区建国路88号智联大厦12层',
  officeAddress: '北京市朝阳区建国路88号智联大厦12层',
  legalPerson: '王建国',
  contactPerson: '张伟',
  contactPhone: '010-85678901',
  email: 'contact@zlbuilding.com',
  fax: '010-85678902',
  postalCode: '100022',
  companyType: '有限责任公司',
  foundedDate: '2005-03-18',
  mainBusiness: '建筑施工、工程总承包、项目管理',
  qualificationLevel: '建筑工程施工总承包一级',
  introduction: '北京智联建设工程有限公司成立于2005年，注册资本5000万元，专业从事建筑工程施工总承包及工程项目管理业务，持有建筑工程施工总承包一级资质，通过ISO9001质量管理体系认证。公司下设投标部、工程部、财务部等专业职能部门，拥有各类注册执业人员60余名，具备承接大型综合性工程项目的完整能力。近年来，公司在京津冀地区成功中标多个重点工程项目，中标金额累计超10亿元。',
  certWarningDays: 30,
  lastModifyTime: '2026-05-20 10:30',
  lastModifier: '系统管理员'
}

/** 项目人员信息库Mock数据 */
export const personnelList = [
  {
    id: 1,
    name: '张伟',
    gender: '男',
    title: '投标总监',
    certs: ['一级建造师（建筑工程）', '项目管理师'],
    years: 15,
    dept: '投标部',
    status: 'active',
    ai: true,
    phone: '138-1234-5678',
    education: '硕士',
    major: '工程管理',
    experience: '主导承接项目投标30余项，中标金额累计超8亿元。'
  },
  {
    id: 2,
    name: '李明',
    gender: '男',
    title: '技术总工',
    certs: ['一级建造师（市政公用）', '工程师'],
    years: 12,
    dept: '工程部',
    status: 'active',
    ai: true,
    phone: '139-8765-4321',
    education: '本科',
    major: '土木工程',
    experience: '主持多项市政基础设施工程项目，具有丰富的技术方案编制经验。'
  },
  {
    id: 3,
    name: '王强',
    gender: '男',
    title: '安全主任',
    certs: ['注册安全工程师'],
    years: 8,
    dept: '工程部',
    status: 'active',
    ai: true,
    phone: '137-6543-2100',
    education: '本科',
    major: '安全工程',
    experience: '负责公司施工安全管理体系建设，主导多项安全专项方案编制。'
  },
  {
    id: 4,
    name: '陈芳',
    gender: '女',
    title: '质量主任',
    certs: ['质量管理工程师', '监理工程师'],
    years: 10,
    dept: '工程部',
    status: 'active',
    ai: true,
    phone: '136-1122-3344',
    education: '本科',
    major: '工程管理',
    experience: '全面负责公司质量管理体系维护，参与ISO9001内审工作。'
  },
  {
    id: 5,
    name: '刘洋',
    gender: '男',
    title: '造价工程师',
    certs: ['注册造价工程师'],
    years: 9,
    dept: '财务部',
    status: 'active',
    ai: true,
    phone: '138-9988-7766',
    education: '本科',
    major: '工程造价',
    experience: '负责公司投标报价核定及成本核算，熟悉房建及市政工程造价体系。'
  },
  {
    id: 6,
    name: '赵丽',
    gender: '女',
    title: '投标专员',
    certs: ['招标师'],
    years: 6,
    dept: '投标部',
    status: 'inactive',
    ai: false,
    phone: '137-0011-2233',
    education: '本科',
    major: '工商管理',
    experience: '（已离职）'
  }
]

/** 企业证书Mock数据 */
export const certificateList = [
  {
    id: 1,
    name: '建筑工程施工总承包一级',
    code: 'JZ2019001',
    issuer: '住房和城乡建设部',
    issuedDate: '2019-03-15',
    expireDate: '2025-06-14',
    type: '资质证书',
    file: '建筑总承包一级资质证书.pdf',
    remark: ''
  },
  {
    id: 2,
    name: '市政公用工程施工总承包二级',
    code: 'SZ2020055',
    issuer: '住房和城乡建设部',
    issuedDate: '2020-06-20',
    expireDate: '2026-06-19',
    type: '资质证书',
    file: '市政总承包二级资质证书.pdf',
    remark: ''
  },
  {
    id: 3,
    name: 'ISO9001质量管理体系认证',
    code: 'ISO-2021-BJ-0089',
    issuer: '中国认证认可监督管理委员会',
    issuedDate: '2021-09-01',
    expireDate: '2024-08-31',
    type: '认证证书',
    file: 'ISO9001认证证书.pdf',
    remark: ''
  },
  {
    id: 4,
    name: '安全生产许可证',
    code: '(京)AQ安许证[2022]004号',
    issuer: '北京市住房和城乡建设委员会',
    issuedDate: '2022-01-10',
    expireDate: '2025-01-09',
    type: '许可证',
    file: '安全生产许可证.pdf',
    remark: ''
  },
  {
    id: 5,
    name: '建筑业企业资质证书',
    code: 'D218011001',
    issuer: '北京市住房和城乡建设委员会',
    issuedDate: '2018-12-15',
    expireDate: '2027-12-14',
    type: '资质证书',
    file: '企业资质证书正本.pdf',
    remark: ''
  }
]

/** 企业业绩档案Mock数据 */
export const performanceList = [
  {
    id: 1,
    name: '北京朝阳区某综合楼工程',
    owner: '北京市朝阳区住房和城乡建设委员会',
    amount: 4800,
    bidDate: '2021-05-20',
    finishDate: '2022-11-30',
    type: '房建工程',
    ai: true,
    scale: '总建筑面积22000㎡，地上18层',
    leader: '张伟',
    address: '北京市朝阳区',
    intro: '综合办公楼工程，含地下2层停车库，总承包建设。',
    files: ['中标通知书（朝阳综合楼）.pdf', '施工合同协议书.pdf']
  },
  {
    id: 2,
    name: '海淀区城市道路改造工程',
    owner: '北京市市政工程管理处',
    amount: 2200,
    bidDate: '2020-08-15',
    finishDate: '2021-12-31',
    type: '市政工程',
    ai: true,
    scale: '改造长度3.5km',
    leader: '李明',
    address: '北京市海淀区',
    intro: '城市主干道改造，含路面、排水、照明综合改造。',
    files: ['中标通知书（海淀道路）.pdf']
  },
  {
    id: 3,
    name: '某企业新建厂房及配套工程',
    owner: '中关村科技园区管理委员会',
    amount: 8600,
    bidDate: '2022-03-01',
    finishDate: '2023-10-15',
    type: '工业厂房',
    ai: true,
    scale: '建筑面积45000㎡',
    leader: '张伟',
    address: '北京市海淀区',
    intro: '工业厂房及配套设施建设，含洁净室工程专项施工。',
    files: ['合同协议书（厂房项目）.pdf', '中标通知书.pdf']
  },
  {
    id: 4,
    name: '顺义区地下管线综合改造',
    owner: '北京市顺义区水务局',
    amount: 1500,
    bidDate: '2023-01-10',
    finishDate: '2023-09-30',
    type: '市政工程',
    ai: true,
    scale: '管网改造约8km',
    leader: '李明',
    address: '北京市顺义区',
    intro: '给排水管网综合改造工程，含综合管廊施工。',
    files: ['中标通知书（顺义管线）.pdf']
  },
  {
    id: 5,
    name: '通州区城市生态修复项目',
    owner: '北京市通州区生态环境局',
    amount: 3200,
    bidDate: '2023-06-20',
    finishDate: '2024-05-31',
    type: '生态修复',
    ai: true,
    scale: '修复面积约120亩',
    leader: '王强',
    address: '北京市通州区',
    intro: '城市生态湿地修复及景观工程，含植被种植、水系治理。',
    files: ['合同书（通州生态）.pdf']
  }
]

/** 财务信息Mock数据 */
export const financeInfo = {
  revenue2023: 18500,
  revenue2024: 22300,
  registeredCapital: 5000,
  paidCapital: 5000,
  totalAssets: 46200,
  netAssets: 28600,
  bankName: '中国建设银行北京朝阳支行',
  bankAccount: '11002826100001234567890',
  bankCode: '105100031885',
  taxId: '91110105MA0GFXX9X1',
  taxpayerType: '是（一般纳税人）',
  taxRate: '增值税 9%（建筑服务）',
  files: [
    { id: 1, name: '2024年度审计报告.pdf', type: '年度审计报告', year: '2024年', uploaded: '2026-03-15', uploader: '王芳', ext: 'pdf' },
    { id: 2, name: '2024年度财务报表合集.xlsx', type: '年度财务报表', year: '2024年', uploaded: '2026-03-15', uploader: '王芳', ext: 'excel' },
    { id: 3, name: '2023年度审计报告.pdf', type: '年度审计报告', year: '2023年', uploaded: '2025-04-10', uploader: '王芳', ext: 'pdf' },
    { id: 4, name: '2023年度资产负债表.xlsx', type: '资产负债表', year: '2023年', uploaded: '2025-04-10', uploader: '王芳', ext: 'excel' },
    { id: 5, name: '开户许可证.pdf', type: '其他财务文件', year: '—', uploaded: '2025-01-20', uploader: '系统管理员', ext: 'pdf' }
  ],
  updateLogs: [
    { time: '2026-05-20 10:30', content: '更新2024年度营业额数据', operator: '王芳（财务人员）' },
    { time: '2026-03-15 14:22', content: '上传2024年度财务报表', operator: '王芳（财务人员）' },
    { time: '2026-01-08 09:45', content: '更新银行账户信息', operator: '系统管理员' }
  ]
}

/** 证书状态计算工具方法 */
export function getCertStatus(expireDate) {
  const today = new Date()
  const exp = new Date(expireDate)
  const diff = Math.floor((exp - today) / 86400000)
  if (diff < 0) return { type: 'expired', label: '已过期', days: diff }
  if (diff <= 30) return { type: 'expiring', label: '即将到期', days: diff }
  return { type: 'valid', label: '有效', days: diff }
}

/** 业绩项目类型颜色映射 */
export const typeColorMap = {
  '房建工程': 'primary',
  '市政工程': 'success',
  '工业厂房': 'warning',
  '生态修复': '',
  '基础设施': 'info'
}
