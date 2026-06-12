/**
 * 工具函数模块
 * 提供通用的辅助方法，如HTML转义、时间格式化等
 */

/**
 * HTML特殊字符转义
 * 防止XSS攻击，将特殊字符转为HTML实体
 * @param {string} s - 需要转义的字符串
 * @returns {string} 转义后的安全字符串
 */
export function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, m => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[m]))
}

/**
 * 获取当前时间的中文格式化字符串
 * 格式：2026/4/30 18:30:00
 * @returns {string} 格式化后的时间字符串
 */
export function now() {
  return new Date().toLocaleString('zh-CN', { hour12: false })
}

/**
 * 根据置信度返回对应的CSS标签类名
 * 高置信度=绿色，中=橙色，低=蓝色
 * @param {string} confidence - 置信度等级（高/中/低）
 * @returns {string} CSS类名
 */
export function confidenceTagClass(confidence) {
  if (confidence === '高') return 'tag-green'
  if (confidence === '中') return 'tag-amber'
  return 'tag-blue'
}

/**
 * 格式化文件大小显示
 * @param {number} bytes - 文件字节数
 * @returns {string} 格式化后的大小字符串（如 "1.5 KB"）
 */
export function formatFileSize(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  return (bytes / (1024 * 1024 * 1024)).toFixed(1) + ' GB'
}

/**
 * 轻量级Markdown转HTML
 * 支持：标题(#/##/###)、表格(|)、粗体(**)、列表(-)、分隔线(---)、换行
 * 用于渲染AI对话回复中的Markdown格式内容
 * @param {string} md - Markdown格式字符串
 * @returns {string} HTML字符串
 */
export function markdownToHtml(md) {
  if (!md) return ''
  const lines = md.split('\n')
  const result = []
  let inTable = false
  let tableHeaderDone = false
  let inList = false

  for (let i = 0; i < lines.length; i++) {
    let line = lines[i]

    /* 标题 */
    if (/^### (.+)/.test(line)) {
      if (inList) { result.push('</ul>'); inList = false }
      if (inTable) { result.push('</tbody></table>'); inTable = false; tableHeaderDone = false }
      result.push(`<h4>${escapeHtml(line.replace(/^### /, ''))}</h4>`)
      continue
    }
    if (/^## (.+)/.test(line)) {
      if (inList) { result.push('</ul>'); inList = false }
      if (inTable) { result.push('</tbody></table>'); inTable = false; tableHeaderDone = false }
      result.push(`<h3>${escapeHtml(line.replace(/^## /, ''))}</h3>`)
      continue
    }
    if (/^# (.+)/.test(line)) {
      if (inList) { result.push('</ul>'); inList = false }
      if (inTable) { result.push('</tbody></table>'); inTable = false; tableHeaderDone = false }
      result.push(`<h2>${escapeHtml(line.replace(/^# /, ''))}</h2>`)
      continue
    }

    /* 分隔线 */
    if (/^-{3,}$/.test(line.trim()) || /^\*{3,}$/.test(line.trim())) {
      if (inList) { result.push('</ul>'); inList = false }
      if (inTable) { result.push('</tbody></table>'); inTable = false; tableHeaderDone = false }
      result.push('<hr>')
      continue
    }

    /* 表格行 */
    if (/^\|/.test(line)) {
      /* 跳过分隔行 |:---|:---| */
      if (/^\|[\s\-:|]+\|/.test(line)) {
        if (!tableHeaderDone && inTable) tableHeaderDone = true
        continue
      }
      if (inList) { result.push('</ul>'); inList = false }
      const cells = line.replace(/^\||\|$/g, '').split('|').map(c => c.trim())
      if (!inTable) {
        result.push('<table><thead><tr>')
        cells.forEach(c => result.push(`<th>${renderInline(c)}</th>`))
        result.push('</tr></thead><tbody>')
        inTable = true
        tableHeaderDone = false
      } else {
        result.push('<tr>')
        cells.forEach(c => result.push(`<td>${renderInline(c)}</td>`))
        result.push('</tr>')
      }
      continue
    } else if (inTable) {
      result.push('</tbody></table>')
      inTable = false
      tableHeaderDone = false
    }

    /* 列表项 */
    if (/^[-*] (.+)/.test(line)) {
      if (!inList) { result.push('<ul>'); inList = true }
      result.push(`<li>${renderInline(line.replace(/^[-*] /, ''))}</li>`)
      continue
    } else if (inList) {
      result.push('</ul>')
      inList = false
    }

    /* 空行 */
    if (line.trim() === '') {
      result.push('<br>')
      continue
    }

    /* 普通段落 */
    result.push(`<p>${renderInline(line)}</p>`)
  }

  if (inList) result.push('</ul>')
  if (inTable) result.push('</tbody></table>')

  return result.join('')
}

/**
 * 处理行内Markdown格式：粗体/斜体/代码
 * @param {string} text - 单行文本
 * @returns {string} 处理后的HTML
 */
function renderInline(text) {
  return escapeHtml(text)
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.+?)\*/g, '<em>$1</em>')
    .replace(/`(.+?)`/g, '<code>$1</code>')
}
