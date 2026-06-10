/**
 * @description RAG 知识库与项目挂载 API（对齐 RagKnowledgeController / ProjectMountController）
 */
import request from '@/utils/request'

// ============================================================
// RAG 知识库管理 /rag/knowledge-base
// ============================================================

/**
 * @description 查询知识库列表
 * @param {Object} params { attr?: 'global'|'project'|'personal' }
 */
export function listKnowledgeBases(params) {
  return request({ url: '/rag/knowledge-base', method: 'get', params })
}

/**
 * @description 查询知识库详情
 * @param {string|number} id 知识库 ID
 */
export function getKnowledgeBase(id) {
  return request({ url: `/rag/knowledge-base/${id}`, method: 'get' })
}

/**
 * @description 创建知识库
 * @param {Object} data RagKbCreateRequest
 */
export function createKnowledgeBase(data) {
  return request({ url: '/rag/knowledge-base', method: 'post', data })
}

/**
 * @description 编辑知识库（Body 含 id）
 * @param {Object} data RagKbCreateRequest
 */
export function updateKnowledgeBase(data) {
  return request({ url: '/rag/knowledge-base', method: 'put', data })
}

/**
 * @description 删除知识库
 * @param {string|number} id 知识库 ID
 */
export function deleteKnowledgeBase(id) {
  return request({ url: `/rag/knowledge-base/${id}`, method: 'delete' })
}

/**
 * @description 查询租户/用户存储容量
 */
export function getCapacity() {
  return request({ url: '/rag/capacity', method: 'get' })
}

// ============================================================
// 知识文件管理 /rag/files
// ============================================================

/**
 * @description 上传知识文件（multipart）
 * @param {string|number} kbId 知识库 ID
 * @param {File} file 本地文件
 */
export function uploadFile(kbId, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/rag/files/upload',
    method: 'post',
    params: { kbId },
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * @description 查询知识库下文件列表
 * @param {string|number} kbId 知识库 ID
 */
export function listFiles(kbId) {
  return request({ url: '/rag/files', method: 'get', params: { kbId } })
}

/**
 * @description 删除知识文件
 * @param {string|number} fileId 文件 ID
 */
export function deleteFile(fileId) {
  return request({ url: `/rag/files/${fileId}`, method: 'delete' })
}

/**
 * @description 重新解析失败文件
 * @param {string|number} fileId 文件 ID
 */
export function reparseFile(fileId) {
  return request({ url: `/rag/files/${fileId}/reparse`, method: 'post' })
}

// ============================================================
// 语义检索 /rag/search
// ============================================================

/**
 * @description 单库或项目级语义检索
 * @param {Object} params { keyword, kbId?, projectId?, topK?, threshold? }
 */
export function semanticSearch(params) {
  return request({ url: '/rag/search', method: 'get', params })
}

// ============================================================
// 项目知识挂载 /project/mount
// ============================================================

/**
 * @description 查询项目已挂载知识库
 * @param {string|number} projectId 项目 ID
 */
export function listMounted(projectId) {
  return request({ url: '/project/mount/list', method: 'get', params: { projectId } })
}

/**
 * @description 查询可挂载知识库（全局+项目）
 * @param {string|number} projectId 项目 ID
 */
export function listAvailable(projectId) {
  return request({ url: '/project/mount/available', method: 'get', params: { projectId } })
}

/**
 * @description 挂载知识库到项目
 * @param {Object} data { projectId, kbId }
 */
export function mountKnowledgeBase(data) {
  return request({ url: '/project/mount', method: 'post', data })
}

/**
 * @description 解除挂载（支持 projectId+kbId 或挂载记录 id）
 * @param {Object} params { projectId?, kbId?, id? }
 */
export function unmountKnowledgeBase(params) {
  return request({ url: '/project/mount', method: 'delete', params })
}

// ============================================================
// 知识子库语义检索 /knowledge/semantic-search
// ============================================================

/**
 * @description 知识子库语义检索（按项目挂载库检索）
 * @param {Object} params { keyword, projectId, limit? }
 */
export function semanticSearchKnowledge(params) {
  return request({ url: '/knowledge/semantic-search', method: 'get', params })
}
