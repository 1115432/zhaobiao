import request from '@/utils/request'

export const projectKbMountApi = {
  list: (projectId) => request.get('/project/kb-mount/list', { params: { projectId } }),

  available: (projectId) => request.get('/project/kb-mount/available', { params: { projectId } }),

  mount: (data) => request.post('/project/kb-mount', data),

  unmount: (id) => request.delete(`/project/kb-mount/${id}`)
}
