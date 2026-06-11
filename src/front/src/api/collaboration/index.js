/**
 * 协同与审批模块 - API接口文件
 * 已对接后端Controller，接口路径与出入参与后端保持一致
 * 后端路由前缀：/collaboration（协同编辑）、/collaboration/version（版本管理）、/collaboration/approval（审批流程）
 */
import request from '@/utils/request'

// ========== 协同编辑接口（CollabEditController） ==========

/** 获取项目列表（实际返回文档列表，projectId=null时返回全部） */
export function listProjects() {
  return request({ url: '/collaboration/project/list', method: 'get' })
}

/** 获取项目下文件列表（根据projectId筛选文档） */
export function listFiles(projectId) {
  return request({ url: '/collaboration/file/list/' + projectId, method: 'get' })
}

/** 获取在线成员列表（后端返回List<String>，当前简化实现返回空列表） */
export function listOnlineMembers(docName) {
  return request({ url: '/collaboration/member/online/' + docName, method: 'get' })
}

/** 获取评论批注列表（后端返回List<BidCollabComment>，字段：id/docName/userId/userName/content/status/anchorIndex/anchorLength/parentId/createTime） */
export function listComments(docName) {
  return request({ url: '/collaboration/comment/list/' + docName, method: 'get' })
}

/** 提交评论批注（后端自动注入userId/userName，入参：docName/content/anchorIndex/anchorLength/parentId） */
export function addComment(data) {
  return request({ url: '/collaboration/comment', method: 'post', data: data })
}

/** 标记评论为已解决（后端将status从0更新为1） */
export function resolveComment(id) {
  return request({ url: '/collaboration/comment/resolve/' + id, method: 'put' })
}

/** 获取协同任务列表（后端返回List<BidCollabTask>，字段：id/docName/title/assigneeId/assigneeName/creatorId/description/deadline/status/createTime） */
export function listTasks(docName) {
  return request({ url: '/collaboration/task/list/' + docName, method: 'get' })
}

/** 创建协同任务（后端自动注入creatorId，入参：docName/title/assigneeId/assigneeName/description/deadline） */
export function addTask(data) {
  return request({ url: '/collaboration/task', method: 'post', data: data })
}

/** 保存文档（触发版本快照，入参：docName/contentText，后端自动递增版本号并创建版本记录） */
export function saveDocument(data) {
  return request({ url: '/collaboration/document/save', method: 'post', data: data })
}

/** 获取文档最新内容（从版本记录中获取最新版本的contentText） */
export function getDocumentContent(docName) {
  return request({ url: '/collaboration/document/content/' + docName, method: 'get' })
}

// ========== 版本管理接口（DocVersionController） ==========

/** 获取版本历史列表（后端返回List<BidDocVersion>，字段：id/docName/versionNo/versionLabel/contentText/fileSize/operatorName/remark/createTime） */
export function listVersions(docName) {
  return request({ url: '/collaboration/version/list/' + docName, method: 'get' })
}

/** 获取版本详情（后端返回BidDocVersion） */
export function getVersion(id) {
  return request({ url: '/collaboration/version/' + id, method: 'get' })
}

/** 版本差异对比（后端@RequestParam接收versionId1和versionId2，返回Map<String,Object>含差异内容） */
export function compareVersions(versionId1, versionId2) {
  return request({ url: '/collaboration/version/compare', method: 'get', params: { versionId1: versionId1, versionId2: versionId2 } })
}

/** 回滚至指定版本（入参：docName/versionId，后端创建新版本记录标记为回滚操作） */
export function rollbackVersion(data) {
  return request({ url: '/collaboration/version/rollback', method: 'post', data: data })
}

/** 添加版本标签（入参：id/versionLabel/remark） */
export function addVersionLabel(data) {
  return request({ url: '/collaboration/version/label', method: 'post', data: data })
}

// ========== 审批流程接口（ApprovalFlowController） ==========

/** 获取待我审批列表（后端返回List<BidApprovalFlow>，字段：id/flowNo/templateId/title/description/docName/projectId/applicantId/applicantName/currentNode/status/urgentFlag/createTime/projectName/records） */
export function listMyApprovals() {
  return request({ url: '/collaboration/approval/mine', method: 'get' })
}

/** 获取我发起的审批列表（可选status过滤：0审批中/1已通过/2已退回/3已撤回） */
export function listSentApprovals(status) {
  return request({ url: '/collaboration/approval/sent', method: 'get', params: { status: status } })
}

/** 获取已处理审批列表 */
export function listDoneApprovals() {
  return request({ url: '/collaboration/approval/done', method: 'get' })
}

/** 获取审批详情（后端返回BidApprovalFlow含records列表，BidApprovalRecord字段：id/flowId/nodeOrder/nodeName/approverId/approverName/action/comment/actionTime/timeoutReminded/createTime） */
export function getApproval(id) {
  return request({ url: '/collaboration/approval/' + id, method: 'get' })
}

/** 发起审批（后端自动注入applicantId/applicantName，入参：templateId/title/description/docName/projectId/urgentFlag） */
export function createApproval(data) {
  return request({ url: '/collaboration/approval', method: 'post', data: data })
}

/** 审批通过（入参：flowId/comment，后端校验当前用户为该节点审批人） */
export function passApproval(data) {
  return request({ url: '/collaboration/approval/pass', method: 'post', data: data })
}

/** 审批退回（入参：flowId/comment，后端更新状态为已退回并通知发起人） */
export function rejectApproval(data) {
  return request({ url: '/collaboration/approval/reject', method: 'post', data: data })
}

/** 撤回审批（仅发起人可撤回，仅审批中状态可撤回） */
export function recallApproval(id) {
  return request({ url: '/collaboration/approval/recall/' + id, method: 'put' })
}

/** 获取审批流程模板列表（后端返回List<BidApprovalFlowTemplate>含nodes，BidApprovalNodeTemplate字段：id/templateId/nodeOrder/nodeName/approverId/approverName/timeoutHours） */
export function listFlowTemplates() {
  return request({ url: '/collaboration/approval/templates', method: 'get' })
}
