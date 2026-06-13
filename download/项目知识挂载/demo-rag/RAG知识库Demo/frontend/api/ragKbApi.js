import request from '@/utils/request'

export const ragKbApi = {
  // 知识库管理
  /** @param {Record<string, string>} [params] 如 { attr: 'global' } */
  list: (params) => request.get('/rag/kb/list', { params: params || {} }),
  detail: (id) => request.get(`/rag/kb/${id}`),
  create: (data) => request.post('/rag/kb', data),
  update: (id, data) => request.put(`/rag/kb/${id}`, data),
  delete: (id) => request.delete(`/rag/kb/${id}`),
  capacity: () => request.get('/rag/kb/capacity'),

  // 文件管理
  uploadFile: (kbId, formData) => request.post(`/rag/file/upload?kbId=${kbId}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  deleteFile: (id) => request.delete(`/rag/file/${id}`),
  fileList: (kbId) => request.get('/rag/file/list', { params: { kbId } }),
  reparse: (id) => request.post(`/rag/file/${id}/reparse`)
}
