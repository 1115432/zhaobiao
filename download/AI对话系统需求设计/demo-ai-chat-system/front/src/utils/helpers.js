/**
 * 工具函数模块 - 提供HTML转义、时间格式化等通用方法
 */

/**
 * HTML转义 - 防止XSS攻击，转义特殊字符
 * @param {string} s - 待转义的字符串
 * @returns {string} 转义后的安全字符串
 */
export function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, m => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[m]))
}

/**
 * 获取当前时间 - 格式化为中文本地化字符串
 * @returns {string} 格式化后的时间字符串，如 2026/6/2 10:30:15
 */
export function formatNow() {
  return new Date().toLocaleString('zh-CN', { hour12: false })
}

/**
 * 格式化时间字符串 - 将ISO格式(2026-06-03T16:49:47.8407516)转为可读格式
 * @param {string} time - ISO时间字符串或已格式化的时间字符串
 * @returns {string} 格式化后的时间字符串，如 2026/6/3 16:49:47
 */
export function formatTime(time) {
  if (!time) return ''
  /* 已是本地化格式则直接返回 */
  if (!time.includes('T')) return time
  const d = new Date(time)
  if (isNaN(d.getTime())) return time
  return d.toLocaleString('zh-CN', { hour12: false })
}

/**
 * 模型配置映射 - 三种大语言模型的信息
 */
export const MODEL_MAP = {
  deepseek: { name: 'DeepSeek', icon: 'DS', cls: 'deepseek', tagCls: 'tag-blue', desc: '深度求索' },
  glm: { name: 'GLM（智谱）', icon: 'GL', cls: 'glm', tagCls: 'tag-green', desc: '智谱AI' },
  kimi: { name: 'Kimi（月之暗面）', icon: 'KM', cls: 'kimi', tagCls: 'tag-violet', desc: '月之暗面' }
}

