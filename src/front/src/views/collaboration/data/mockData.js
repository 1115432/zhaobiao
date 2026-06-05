/**
 * 协同与审批模块 - Mock数据
 * 包含协同编辑、版本管理、审批流程三个子模块的模拟数据
 */

// ========== 项目列表 ==========
export const projectList = [
  { id: '1', name: '2026年某市政府采购信息化系统建设' },
  { id: '2', name: '2025年省级医疗信息化平台升级改造' },
  { id: '3', name: '智慧城市综合管理平台项目' },
  { id: '4', name: '某国企智能运维系统采购' },
  { id: '5', name: '某高校数字化校园建设' }
]

// ========== 文件列表 ==========
export const fileList = [
  { id: '1', name: '技术方案.docx', currentVersion: 'V2.1' },
  { id: '2', name: '商务报价表.xlsx', currentVersion: 'V1.2' },
  { id: '3', name: '资质材料汇总.docx', currentVersion: 'V1.0' },
  { id: '4', name: '项目实施计划.docx', currentVersion: 'V1.1' },
  { id: '5', name: '投标函.docx', currentVersion: 'V1.0' }
]

// ========== 用户颜色映射 ==========
export const userColors = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

/**
 * 根据用户名获取颜色
 * @param {string} name - 用户名
 * @returns {string} 颜色值
 */
export function getUserColor(name) {
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return userColors[Math.abs(hash) % userColors.length]
}

// ========== 在线成员列表 ==========
export const onlineMembers = [
  { id: '1', name: '张伟', role: '项目经理', color: '#1c3a6e', status: 'editing', editingSection: '第三章 项目实施' },
  { id: '2', name: '李娜', role: '投标专员', color: '#25aac4', status: 'editing', editingSection: '第五章 商务响应' },
  { id: '3', name: '王芳', role: '财务人员', color: '#3aad6e', status: 'online', editingSection: '' },
  { id: '4', name: '赵明', role: '投标专员', color: '#8a5fc8', status: 'online', editingSection: '' },
  { id: '5', name: '陈建国', role: '部门经理', color: '#e07b3a', status: 'online', editingSection: '' }
]

// ========== 评论批注列表 ==========
export const commentList = [
  {
    id: '1', userName: '张伟', color: '#1c3a6e',
    location: '第二章 · 技术方案',
    content: 'AI模块的技术路线需要补充大语言模型私有化部署的具体方案，包括算力需求和部署架构。',
    time: '05-26 09:15', status: 'pending',
    replies: [
      { userName: '李娜', color: '#25aac4', content: '已补充Llama-3.1-70B部署方案，详见第二章修订版。', time: '05-26 10:30' }
    ]
  },
  {
    id: '2', userName: '李娜', color: '#25aac4',
    location: '第三章 · 项目实施',
    content: '项目实施计划的里程碑节点需要与招标文件要求对齐，建议增加中期验收节点。',
    time: '05-26 09:30', status: 'pending',
    replies: []
  },
  {
    id: '3', userName: '王芳', color: '#3aad6e',
    location: '第五章 · 商务响应',
    content: '商务报价表格式请严格参照招标文件附件三，报价金额需由财务核定后填入，不能留空。',
    time: '05-26 09:15', status: 'pending',
    replies: []
  },
  {
    id: '4', userName: '赵明', color: '#8a5fc8',
    location: '第四章 · 质量保障',
    content: '质量保障体系需补充ISO9001认证说明，这是招标文件的硬性要求。',
    time: '05-25 16:40', status: 'resolved',
    replies: []
  },
  {
    id: '5', userName: '张伟', color: '#1c3a6e',
    location: '第一章 · 项目概述',
    content: '项目概述部分需要增加与同类项目的差异化说明，突出我们的技术优势。',
    time: '05-25 14:20', status: 'resolved',
    replies: [
      { userName: '李娜', color: '#25aac4', content: '已补充差异化分析段落。', time: '05-25 15:10' }
    ]
  }
]

// ========== 协同任务列表 ==========
export const taskList = [
  { id: '1', title: '补充技术方案AI模块详细说明', assignee: '李娜', deadline: '2026-05-27', status: 'doing' },
  { id: '2', title: '添加企业资质证书扫描件', assignee: '赵明', deadline: '2026-05-26', status: 'done' },
  { id: '3', title: '完善项目实施计划甘特图', assignee: '张伟', deadline: '2026-05-28', status: 'doing' },
  { id: '4', title: '商务报价表格式校对与金额确认', assignee: '王芳', deadline: '2026-05-27', status: 'pending' },
  { id: '5', title: '投标文件整体格式规范检查', assignee: '李娜', deadline: '2026-05-29', status: 'pending' }
]

// ========== 版本历史列表 ==========
export const versionList = [
  {
    id: 'v21', version: 'V2.1', label: '当前版本', labelType: 'current', isCurrent: true,
    operator: '李娜', time: '2026-05-26 14:30',
    remark: '补充AI模块部署方案，更新质量保障体系ISO认证说明',
    size: '2.4MB'
  },
  {
    id: 'v20', version: 'V2.0', label: '提交审批版', labelType: 'approval',
    operator: '张伟', time: '2026-05-22 16:00',
    remark: '完成全部章节初稿，提交部门审核',
    size: '2.1MB'
  },
  {
    id: 'v13', version: 'V1.3', label: '', labelType: '',
    operator: '李娜', time: '2026-05-20 11:20',
    remark: '更新商务报价表，补充项目实施计划',
    size: '1.9MB'
  },
  {
    id: 'v12', version: 'V1.2', label: '', labelType: '',
    operator: '赵明', time: '2026-05-18 09:45',
    remark: '添加资质材料章节，补充企业证书信息',
    size: '1.7MB'
  },
  {
    id: 'v11', version: 'V1.1', label: '', labelType: '',
    operator: '张伟', time: '2026-05-15 15:30',
    remark: '完善技术方案章节，增加系统架构图',
    size: '1.5MB'
  }
]

// ========== 审批流程模板 ==========
export const flowTemplates = [
  {
    id: '1', name: '标准投标文件审批（3节点）',
    nodes: [
      { index: 1, name: '当前用户', role: '发起', type: 'origin' },
      { index: 2, name: '张伟', role: '技术审核', type: 'next' },
      { index: 3, name: '陈建国', role: '部门经理', type: 'next' },
      { index: 4, name: '刘总', role: '最终审批', type: 'next' }
    ]
  },
  {
    id: '2', name: '快速通道审批（2节点）',
    nodes: [
      { index: 1, name: '当前用户', role: '发起', type: 'origin' },
      { index: 2, name: '陈建国', role: '部门经理', type: 'next' },
      { index: 3, name: '刘总', role: '最终审批', type: 'next' }
    ]
  },
  {
    id: '3', name: '高层重点项目审批（4节点）',
    nodes: [
      { index: 1, name: '当前用户', role: '发起', type: 'origin' },
      { index: 2, name: '张伟', role: '技术负责人', type: 'next' },
      { index: 3, name: '李部长', role: '专业审核', type: 'next' },
      { index: 4, name: '陈建国', role: '部门经理', type: 'next' },
      { index: 5, name: '刘总', role: '最终审批', type: 'next' }
    ]
  }
]

// ========== 审批单列表 ==========
export const approvalList = {
  // 待我审批
  mine: [
    {
      id: 'a1', title: '技术方案审批申请', status: 'pending-me', statusText: '待我审批',
      applicant: '李娜', applyTime: '2026-05-26 14:35',
      file: '技术方案.docx（V2.1）', projectName: '2026年某市政府采购信息化系统建设',
      flowNodes: [
        { index: 1, name: '李娜', role: '发起人', status: 'done', result: 'passed', comment: '提交审批，请各位领导审核。', time: '2026-05-26 14:35' },
        { index: 2, name: '张伟', role: '技术审核', status: 'done', result: 'passed', comment: '技术方案整体可行，AI模块部署方案需关注算力配置。', time: '2026-05-26 15:20' },
        { index: 3, name: '陈建国', role: '部门经理 · 业务审核', status: 'current', result: '', comment: '', time: '' },
        { index: 4, name: '刘总', role: '高管领导 · 最终审批', status: 'todo', result: '', comment: '', time: '' }
      ]
    },
    {
      id: 'a2', title: '商务报价表审批申请', status: 'pending-me', statusText: '待我审批',
      applicant: '王芳', applyTime: '2026-05-25 10:00',
      file: '商务报价表.xlsx（V1.2）', projectName: '2026年某市政府采购信息化系统建设',
      flowNodes: [
        { index: 1, name: '王芳', role: '发起人', status: 'done', result: 'passed', comment: '报价已由财务核定，请审核。', time: '2026-05-25 10:00' },
        { index: 2, name: '陈建国', role: '部门经理', status: 'current', result: '', comment: '', time: '' }
      ]
    }
  ],
  // 我发起的
  sent: [
    {
      id: 'a3', title: '项目实施计划审批申请', status: 'processing', statusText: '审批中',
      applicant: '当前用户', applyTime: '2026-05-24 09:00',
      file: '项目实施计划.docx（V1.1）', projectName: '2026年某市政府采购信息化系统建设',
      flowNodes: [
        { index: 1, name: '当前用户', role: '发起人', status: 'done', result: 'passed', comment: '实施计划已完成，请审核。', time: '2026-05-24 09:00' },
        { index: 2, name: '张伟', role: '技术审核', status: 'done', result: 'passed', comment: '计划合理，建议增加中期验收节点。', time: '2026-05-24 11:30' },
        { index: 3, name: '陈建国', role: '部门经理', status: 'current', result: '', comment: '', time: '' }
      ]
    },
    {
      id: 'a4', title: '资质材料审批申请', status: 'rejected', statusText: '已退回',
      applicant: '当前用户', applyTime: '2026-05-22 14:00',
      file: '资质材料汇总.docx（V1.0）', projectName: '智慧城市综合管理平台项目',
      flowNodes: [
        { index: 1, name: '当前用户', role: '发起人', status: 'done', result: 'passed', comment: '资质材料已整理完成。', time: '2026-05-22 14:00' },
        { index: 2, name: '张伟', role: '技术审核', status: 'done', result: 'rejected', comment: '缺少ISO27001认证材料，请补充后重新提交。', time: '2026-05-22 16:45' }
      ]
    }
  ],
  // 已处理
  done: [
    {
      id: 'a5', title: '投标函审批申请', status: 'passed', statusText: '已通过',
      applicant: '赵明', applyTime: '2026-05-20 09:30',
      file: '投标函.docx（V1.0）', projectName: '某国企智能运维系统采购',
      flowNodes: [
        { index: 1, name: '赵明', role: '发起人', status: 'done', result: 'passed', comment: '投标函已按模板编制完成。', time: '2026-05-20 09:30' },
        { index: 2, name: '当前用户', role: '技术审核', status: 'done', result: 'passed', comment: '内容规范，同意通过。', time: '2026-05-20 10:15' },
        { index: 3, name: '陈建国', role: '部门经理', status: 'done', result: 'passed', comment: '同意。', time: '2026-05-20 14:00' }
      ]
    }
  ]
}

// ========== 文档预览内容 ==========
export const docPreviewContent = {
  title: '2026年某市政府采购信息化系统建设 - 技术方案',
  subtitle: '版本 V2.1 | 编制人：张伟、李娜 | 日期：2026年5月',
  chapters: [
    {
      title: '第一章  项目概述',
      paragraphs: [
        '本项目旨在为某市政府构建一体化采购信息化系统，涵盖采购计划管理、供应商管理、电子招投标、合同管理、履约验收等全流程环节，实现采购业务数字化、智能化转型。',
        '项目总预算约2,380万元，建设周期18个月，要求系统支持不少于500并发用户在线操作，数据存储周期不低于5年。'
      ]
    },
    {
      title: '第二章  技术方案',
      paragraphs: [
        '本方案采用微服务架构，基于云原生技术体系，构建四层技术架构：基础设施层（IaaS）、平台服务层（PaaS）、应用服务层（SaaS）和展现层。',
        '核心AI分析功能采用大语言模型（基于Llama-3.1-70B私有化部署）+ 知识图谱的混合技术路线，通过向量数据库（Milvus 2.3）实现历史数据的语义检索与智能推荐，结合RAG技术提升文本生成质量。'
      ]
    },
    {
      title: '第三章  项目实施',
      paragraphs: [
        '项目实施分为四个阶段：需求确认与设计（3个月）、开发与测试（8个月）、试运行与优化（4个月）、正式上线与验收（3个月）。',
        '项目团队配置：项目经理1人、技术负责人1人、开发工程师8人、测试工程师3人、UI设计师2人。'
      ]
    },
    {
      title: '第四章  质量保障',
      paragraphs: [
        '质量保障体系遵循CMMI Level 3过程规范，并获得ISO9001质量管理体系认证，建立完善的测试管理体系，包括单元测试、集成测试、系统测试、压力测试四个层次，测试覆盖率不低于80%。'
      ]
    },
    {
      title: '第五章  商务响应',
      paragraphs: [
        '商务报价严格按照招标文件附件三的格式编制，',
        '项目总报价为人民币 ¥ 2,380.00 万元（含税），其中软件开发费用 1,680 万元，硬件采购费用 420 万元，实施及培训费用 280 万元。'
      ]
    }
  ]
}
