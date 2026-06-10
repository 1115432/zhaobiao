/**
 * AI 对话面板 Mock 数据
 * 后端接口未开发，供招标文件解析页右侧 AI 助手使用
 */

/** 可选大模型列表 */
export const MOCK_MODELS = [
  { value: 'deepseek', label: 'DeepSeek-V3' },
  { value: 'glm', label: 'GLM-4-Flash' },
  { value: 'kimi', label: 'Kimi-Latest' }
]

/** 默认对话消息（约 5 条） */
export const MOCK_CHAT_MESSAGES = [
  {
    id: '1',
    role: 'bot',
    model: 'DeepSeek-V3',
    time: '09:42',
    content: '您好！我已加载"某市政道路改造工程（一期）"的解析结果，可以帮您：<br>• 废标风险分析<br>• 评分标准详解<br>• 资质要求查询<br>• 投标策略建议<br><br>请问您想了解哪方面？'
  },
  {
    id: '2',
    role: 'user',
    time: '09:43',
    content: '帮我分析这份招标文件的主要废标风险'
  },
  {
    id: '3',
    role: 'bot',
    model: 'DeepSeek-V3',
    time: '09:43',
    content: '根据解析结果，<strong>高危废标项共3项</strong>：<br><br>🔴 <strong>资质要求</strong>：须持市政公用工程施工总承包<strong>一级</strong>资质<br><br>🔴 <strong>投标保证金</strong>：须在截止前到账 <strong>50万元整</strong><br><br>🔴 <strong>签字盖章</strong>：正本须法定代表人签字并加盖企业公章'
  },
  {
    id: '4',
    role: 'user',
    time: '09:44',
    content: '商务标评分权重是多少？'
  },
  {
    id: '5',
    role: 'bot',
    model: 'DeepSeek-V3',
    time: '09:44',
    content: '商务标（报价）共 <strong>40分</strong>，低价优先法：<br>• 基准价 = 有效报价算术平均值<br>• 等于基准价 → 40分<br>• 每高于1% → 扣0.5分'
  }
]

/** 历史对话列表 Mock */
export const MOCK_CHAT_HISTORY = [
  { id: 'h1', title: '某市政道路改造工程（一期）招标分析', model: 'DeepSeek-V3', count: 4, time: '今天 09:42' },
  { id: 'h2', title: '综合管线工程废标风险与应对策略', model: 'GLM-4-Flash', count: 6, time: '昨天 15:23' },
  { id: 'h3', title: '智慧园区项目技术标评分优化建议', model: 'Kimi-Latest', count: 8, time: '2026-05-24' }
]

/** 关联文件下拉选项 */
export const MOCK_FILE_CONTEXTS = [
  '当前文件：某市政道路改造工程（一期）',
  '全局对话（不关联文件）',
  '智慧园区综合管理系统采购招标文件'
]

/**
 * 模拟 AI 回复（关键词匹配）
 * @param {string} question 用户问题
 * @returns {string} 回复 HTML
 */
export function mockAiReply(question) {
  if (/废标|风险/.test(question)) {
    return '已识别到 <strong>3项高危废标风险</strong>，建议优先核查资质等级、保证金到账与签字盖章要求。'
  }
  if (/评分|商务/.test(question)) {
    return '商务标权重 <strong>40分</strong>，技术标 <strong>30分</strong>，建议报价控制在基准价 ±2% 区间。'
  }
  return '已收到您的问题，我将结合当前文件的解析结果为您分析，请稍候…'
}
