/**
 * @description RAG 知识库前端常量与字段映射（对齐后端 RagKnowledgeBase / RagKnowledgeFile）
 */

/** 知识库属性选项（value 对齐后端 attr：global/project/personal） */
export const KB_ATTR_OPTIONS = [
  { value: 'global', label: '全局' },
  { value: 'project', label: '项目' },
  { value: 'personal', label: '个人' }
]

/** 知识库图标选项 */
export const KB_ICON_OPTIONS = ['📚', '🏗', '📋', '📖', '🏥', '⚖', '🔬']

/** 属性 value → 中文标签 */
export const KB_ATTR_LABEL = {
  global: '全局',
  project: '项目',
  personal: '个人'
}

/** 属性中文标签 → Element Tag 类型 */
export const KB_ATTR_TAG = {
  全局: 'primary',
  项目: '',
  个人: 'info'
}

/** 解析状态码 → 展示文本（对齐后端 parseStatus 0~3） */
export const PARSE_STATUS_MAP = {
  0: '待解析',
  1: '解析中',
  2: '解析成功',
  3: '解析失败'
}

/** 向量化状态码 → 展示文本（对齐后端 vectorStatus 0~3） */
export const VECTOR_STATUS_MAP = {
  0: '待向量化',
  1: '向量化中',
  2: '向量化成功',
  3: '向量化失败'
}

/** 解析状态 Tag 颜色映射 */
export const PARSE_STATUS_TAG = {
  待解析: 'info',
  解析中: 'warning',
  解析成功: 'success',
  解析失败: 'danger'
}

/** 向量化状态 Tag 颜色映射 */
export const VECTOR_STATUS_TAG = {
  待向量化: 'info',
  向量化中: 'warning',
  向量化成功: 'success',
  向量化失败: 'danger'
}

/**
 * @description 将后端 attr 转为中文标签
 * @param {string} attr 后端属性值
 * @returns {string} 中文标签
 */
export function attrToLabel(attr) {
  return KB_ATTR_LABEL[attr] || attr || '—'
}

/**
 * @description 将中文标签转为后端 attr 值
 * @param {string} label 中文标签
 * @returns {string} 后端属性值
 */
export function attrToValue(label) {
  const hit = KB_ATTR_OPTIONS.find(item => item.label === label)
  return hit ? hit.value : label
}

/**
 * @description 解析状态码转展示文本
 * @param {number|string} status 状态码
 * @returns {string} 展示文本
 */
export function parseStatusText(status) {
  return PARSE_STATUS_MAP[Number(status)] || '未知'
}

/**
 * @description 向量化状态码转展示文本
 * @param {number|string} status 状态码
 * @returns {string} 展示文本
 */
export function vectorStatusText(status) {
  return VECTOR_STATUS_MAP[Number(status)] || '未知'
}

/**
 * @description 字节数格式化为可读文件大小
 * @param {number|string} bytes 字节数
 * @returns {string} 如 1.2 MB
 */
export function formatFileSize(bytes) {
  const size = Number(bytes) || 0
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(1) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

/**
 * @description 将 RagCapacityVO 转为容量条展示结构
 * @param {Object} vo 后端容量对象
 * @returns {Object} { usedGb, totalGb, percent }
 */
export function mapCapacityVo(vo) {
  if (!vo) {
    return { usedGb: 0, totalGb: 5, percent: 0 }
  }
  const total = Number(vo.totalCapacity) || 0
  const used = Number(vo.usedCapacity) || 0
  const gb = 1024 * 1024 * 1024
  return {
    usedGb: Number((used / gb).toFixed(1)),
    totalGb: Number((total / gb).toFixed(1)) || 5,
    percent: vo.usedPercent != null ? vo.usedPercent : (total > 0 ? Math.round(used * 100 / total) : 0)
  }
}

/**
 * @description 将 SearchResultVO 转为抽屉展示结构
 * @param {Object} item 检索结果
 * @returns {Object} 抽屉行数据
 */
export function mapSearchResult(item) {
  const score = item.score != null ? Math.round(Number(item.score) * 100) : 0
  return {
    title: item.fileName || '知识片段',
    snippet: item.snippet || item.content || '',
    file: item.fileName || '—',
    score
  }
}

/**
 * @description 规范化知识库列表行（ID 转字符串、属性转中文）
 * @param {Object} row 后端知识库对象
 * @returns {Object} 表格行
 */
export function mapKnowledgeBase(row) {
  const mountCount = row.mountedCount != null ? row.mountedCount : (row.mountCount != null ? row.mountCount : 0)
  return {
    ...row,
    id: row.id != null ? String(row.id) : row.id,
    attr: attrToLabel(row.attr),
    attrValue: row.attr,
    mountCount,
    totalSize: formatFileSize(row.totalSize),
    createTime: row.createTime ? String(row.createTime).slice(0, 10) : '—'
  }
}

/**
 * @description 规范化知识文件行
 * @param {Object} row 后端文件对象
 * @returns {Object} 表格行
 */
export function mapKnowledgeFile(row) {
  return {
    ...row,
    id: row.id != null ? String(row.id) : row.id,
    kbId: row.kbId != null ? String(row.kbId) : row.kbId,
    fileSize: formatFileSize(row.fileSize),
    parseStatus: parseStatusText(row.parseStatus),
    vectorStatus: vectorStatusText(row.vectorStatus),
    parseStatusCode: Number(row.parseStatus),
    vectorStatusCode: Number(row.vectorStatus),
    uploadTime: row.createTime ? String(row.createTime).slice(0, 10) : '—'
  }
}

/**
 * @description 规范化挂载列表行
 * @param {Object} row 后端 MountVO
 * @returns {Object} 表格行
 */
export function mapMountRow(row) {
  return {
    id: row.mountId,
    kbId: row.kbId,
    name: row.kbName,
    attr: attrToLabel(row.kbAttr),
    icon: row.icon,
    iconColor: row.iconColor,
    fileCount: row.fileCount,
    vectorCount: row.vectorCount,
    mountTime: row.mountTime ? String(row.mountTime).replace('T', ' ').slice(0, 16) : '—'
  }
}
