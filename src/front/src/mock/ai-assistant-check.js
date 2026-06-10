/**
 * @description 文件智能检查 Mock 数据模块
 * @description 后端检查接口未就绪时，前端使用本地 mock 驱动页面交互
 */

/** 待检查文件列表（对齐 HTML 原型） */
export const MOCK_CHECK_FILES = [
  { id: '1', label: '某市政道路改造工程（一期）投标文件_v1.4.docx（当前版本）' },
  { id: '2', label: '智慧园区综合管理系统采购投标文件_v2.1.docx' },
  { id: '3', label: '污水处理厂扩建工程投标文件_v1.0.docx' },
  { id: '4', label: '某医院信息化系统投标文件_v3.2.docx' }
]

/** 默认检查报告详情 */
const MOCK_CHECK_DETAIL = {
  id: '1',
  fileId: '1',
  checkStatus: 'checked',
  totalScore: 82,
  errorCount: 3,
  warnCount: 5,
  okCount: 2,
  checkTime: '2026-05-26 15:58',
  checkResult: JSON.stringify({
    dimensions: [
      { key: 'all', name: '综合评分', score: 82, status: 'warn', issueCount: 10 },
      { key: 'complete', name: '完整性检查', score: 95, status: 'ok', issueCount: 1 },
      { key: 'consist', name: '一致性检查', score: 78, status: 'warn', issueCount: 3 },
      { key: 'error', name: '常见错误检测', score: 85, status: 'warn', issueCount: 2 },
      { key: 'comply', name: '合规性审查', score: 70, status: 'fail', issueCount: 2 },
      { key: 'sensitive', name: '敏感信息检查', score: 100, status: 'ok', issueCount: 0 }
    ],
    issues: [
      { id: 'i1', dim: 'comply', sev: 'high', desc: '投标报价（3,160万元）与工程量清单合计金额（3,187万元）不一致，差额27万元', detail: '商务标封面报价 vs 工程量清单汇总表', fix: '核查各分项单价并重新汇总，确保封面总价与清单合计完全一致' },
      { id: 'i2', dim: 'comply', sev: 'high', desc: '投标文件正本缺少法定代表人签字页（第5章规定必须签字）', detail: '投标文件第一章 第5页', fix: '打印签字页，完成法定代表人或授权代理人签字并加盖公章后重新归并' },
      { id: 'i3', dim: 'consist', sev: 'high', desc: '施工进度计划总工期为19个月，与招标文件要求的18个月不符', detail: '技术标 第四章 施工进度计划表', fix: '重新调整施工进度计划，压缩至18个月内，并更新相关里程碑节点' },
      { id: 'i4', dim: 'consist', sev: 'med', desc: '投标函中的项目编号（SZGC-2026-0524-00）与招标文件编号（SZGC-2026-0524-001）不一致', detail: '投标书 第一章 投标函 第2行', fix: '将投标函中的项目编号更正为 SZGC-2026-0524-001' },
      { id: 'i5', dim: 'error', sev: 'med', desc: '第三章企业业绩表格中存在空白单元格（第4行"竣工验收日期"列未填写）', detail: '第三章 企业业绩 第4行', fix: '补充第4个业绩项的竣工验收日期，并附竣工验收文件扫描件' },
      { id: 'i6', dim: 'error', sev: 'med', desc: '技术方案中多处字体不统一（混用宋体和微软雅黑），不符合统一排版要求', detail: '第四章 技术标 第3节、第7节', fix: '统一正文字体为宋体12号，标题为黑体，使用格式刷统一处理' },
      { id: 'i7', dim: 'consist', sev: 'med', desc: '偏离表第6项显示"BIM应用方案：未响应"，可能影响2分加分项', detail: 'BIM应用方案为加分项，提供则得2分', fix: '如有余力，在提交前补充BIM应用专项方案' },
      { id: 'i8', dim: 'complete', sev: 'med', desc: '社保缴纳证明仅覆盖项目经理，技术负责人及造价工程师的社保证明未附', detail: '第三章 §3.2 要求', fix: '从人事部门取得技术负责人和造价工程师近6个月社保缴纳记录，附入第三章' },
      { id: 'i9', dim: 'complete', sev: 'low', desc: '绿色施工方案未包含施工废弃物处置承诺（招标文件建议性条款）', detail: '非强制要求，属于加分项内容完善建议', fix: '在绿色施工方案中补充施工废弃物分类处置、减量化措施的说明' },
      { id: 'i10', dim: 'error', sev: 'low', desc: '封面页缺少副本标识（正本已有"正本"字样，副本未标注"副本 X/3"）', detail: '招标文件要求正本1份、副本3份', fix: '在打印副本时，在封面加盖或标注"副本 1/3""副本 2/3""副本 3/3"' }
    ],
    coverage: [
      { label: '商务标（报价）40分', status: 'ok', text: '已覆盖' },
      { label: '技术标（施工方案）30分', status: 'ok', text: '已覆盖' },
      { label: '企业类似业绩 10分', status: 'ok', text: '已覆盖（3项）' },
      { label: '项目班子综合 10分', status: 'warn', text: '部分覆盖' },
      { label: '企业信用等级 5分', status: 'ok', text: '已覆盖（AA级）' },
      { label: '绿色施工方案 3分', status: 'ok', text: '已覆盖' },
      { label: 'BIM应用方案 2分', status: 'fail', text: '未覆盖（-2分）' }
    ],
    history: [
      { version: 'v1.4', score: 82, issueCount: 10 },
      { version: 'v1.3', score: 71, issueCount: 15 },
      { version: 'v1.0', score: 58, issueCount: 22 }
    ]
  })
}

/**
 * 获取检查报告详情（mock）
 * @param {string} id 报告/文件 ID
 * @returns {Promise<{data: Object}>}
 */
export function mockGetCheckResult(id) {
  return Promise.resolve({
    data: { ...MOCK_CHECK_DETAIL, id: id || '1', fileId: id || '1' }
  })
}

/**
 * 启动检查（mock）
 * @param {Object} data 检查参数
 * @returns {Promise<{data: string}>}
 */
export function mockStartCheck(data) {
  return Promise.resolve({ data: data.fileId || '1' })
}

/**
 * 更新检查状态（mock）
 * @param {string} id 报告 ID
 * @param {string} checkStatus 状态
 * @returns {Promise<{code: number}>}
 */
export function mockUpdateCheckStatus(id, checkStatus) {
  return Promise.resolve({ code: 200, data: { id, checkStatus } })
}
