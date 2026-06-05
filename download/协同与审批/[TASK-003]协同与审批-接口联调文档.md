# [TASK-003] 协同与审批 - 接口联调文档

## 1. 概述

本文档记录"协同与审批"模块前后端接口联调的完整映射关系，包括API路径、请求参数、响应字段、前端调用位置及字段对齐说明。

## 2. 协同编辑接口（CollabEditController）

### 2.1 获取项目列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/project/list` |
| 前端API | `listProjects()` |
| 调用位置 | `edit/index.vue` → `loadProjects()`；`approval/index.vue` → `loadBaseData()`；`version/index.vue` → `loadProjects()` |
| 请求参数 | 无 |
| 响应字段 | `data: [{id, docName, docTitle, docType, projectId, currentVersion, createdBy, createTime, updatedBy, updateTime, projectName}]` |
| 字段对齐 | 前端使用 `id`（项目ID）、`docTitle`（项目名称显示）、`projectId` |

### 2.2 获取文件列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/file/list/{projectId}` |
| 前端API | `listFiles(projectId)` |
| 调用位置 | `edit/index.vue` → `loadFiles()`；`approval/index.vue` → `onProjectChangeInCreate()`；`version/index.vue` → `loadFiles()` |
| 请求参数 | `projectId`（路径参数） |
| 响应字段 | `data: [{id, docName, docTitle, docType, projectId, currentVersion, createdBy, createTime}]` |
| 字段对齐 | 前端使用 `id`（文件ID）、`docName`（文件唯一标识/Yjs房间名）、`docTitle`（显示名称）、`currentVersion`（当前版本号） |

### 2.3 获取在线成员

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/member/online/{docId}` |
| 前端API | `listOnlineMembers(docId)` |
| 调用位置 | `edit/index.vue` → `loadCollabData()` |
| 请求参数 | `docId`（路径参数，文档docName） |
| 响应字段 | `data: ["用户名1", "用户名2"]`（List<String>） |
| 字段对齐 | 前端遍历字符串数组，通过 `getUserColor(name)` 哈希函数生成颜色 |

### 2.4 获取批注列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/comment/list/{docId}` |
| 前端API | `listComments(docId)` |
| 调用位置 | `edit/index.vue` → `loadCollabData()` |
| 请求参数 | `docId`（路径参数） |
| 响应字段 | `data: [{id, docName, userId, userName, content, status, anchorIndex, anchorLength, parentId, createTime, updateTime}]` |
| 字段对齐 | `status`: 0=待解决, 1=已解决；前端 `CommentItem` 使用 `userName`、`content`、`createTime`、`status` |

### 2.5 添加批注

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/comment` |
| 前端API | `addComment(data)` |
| 调用位置 | `edit/index.vue` → `submitComment()` |
| 请求参数 | `{docName, content}` |
| 响应字段 | `data: commentId`（新增批注ID） |

### 2.6 解决批注

| 项目 | 说明 |
|------|------|
| 后端接口 | `PUT /collaboration/comment/resolve/{commentId}` |
| 前端API | `resolveComment(commentId)` |
| 调用位置 | `edit/index.vue` → `onToggleComment()` |
| 请求参数 | `commentId`（路径参数） |
| 响应字段 | `data: null` |

### 2.7 获取任务列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/task/list/{docId}` |
| 前端API | `listTasks(docId)` |
| 调用位置 | `edit/index.vue` → `loadCollabData()` |
| 请求参数 | `docId`（路径参数） |
| 响应字段 | `data: [{id, docName, title, assigneeId, assigneeName, creatorId, description, deadline, status, createTime}]` |
| 字段对齐 | `status`: 0=待处理, 1=已完成, 2=已逾期；前端 `TaskItem` 使用 `title`、`assigneeName`、`deadline`、`status` |

### 2.8 添加任务

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/task` |
| 前端API | `addTask(data)` |
| 调用位置 | `edit/index.vue` → `createTask()` |
| 请求参数 | `{docName, title, assigneeId, assigneeName, deadline, description}` |
| 响应字段 | `data: taskId` |

### 2.9 保存文档

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/document/save` |
| 前端API | `saveDocument(data)` |
| 调用位置 | `edit/index.vue` → `saveDoc()` |
| 请求参数 | `{docName}` |
| 响应字段 | `data: null` |

## 3. 审批流程接口（ApprovalFlowController）

### 3.1 待我审批列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/approval/mine` |
| 前端API | `listMyApprovals()` |
| 调用位置 | `approval/index.vue` → `loadApprovalList()`（mine tab） |
| 请求参数 | 无 |
| 响应字段 | `data: [{id, flowNo, templateId, title, description, docName, projectId, applicantId, applicantName, currentNode, status, urgentFlag, createTime, projectName, records}]` |

### 3.2 我发起的审批列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/approval/sent` |
| 前端API | `listSentApprovals()` |
| 调用位置 | `approval/index.vue` → `loadApprovalList()`（sent tab） |
| 请求参数 | 无 |
| 响应字段 | 同3.1 |

### 3.3 已处理审批列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/approval/done` |
| 前端API | `listDoneApprovals()` |
| 调用位置 | `approval/index.vue` → `loadApprovalList()`（done tab） |
| 请求参数 | 无 |
| 响应字段 | 同3.1 |

### 3.4 审批详情

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/approval/{approvalId}` |
| 前端API | `getApproval(approvalId)` |
| 调用位置 | `approval/index.vue` → `selectApproval()` |
| 请求参数 | `approvalId`（路径参数） |
| 响应字段 | `data: {id, flowNo, templateId, title, description, docName, projectId, applicantId, applicantName, currentNode, status, urgentFlag, createTime, projectName, records: [{id, flowId, nodeOrder, nodeName, approverId, approverName, action, comment, actionTime}]}` |
| 字段对齐 | `status`: 0=审批中, 1=已通过, 2=已退回, 3=已撤回；`records` 中 `action`: pass/reject/recall |

### 3.5 发起审批

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/approval` |
| 前端API | `createApproval(data)` |
| 调用位置 | `approval/index.vue` → `doCreateApproval()` |
| 请求参数 | `{templateId, title, description, docName, projectId}` |
| 响应字段 | `data: flowId` |

### 3.6 审批通过

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/approval/pass` |
| 前端API | `passApproval(data)` |
| 调用位置 | `approval/index.vue` → `doApprovalAction()` |
| 请求参数 | `{flowId, comment}` |
| 响应字段 | `data: null` |

### 3.7 审批退回

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/approval/reject` |
| 前端API | `rejectApproval(data)` |
| 调用位置 | `approval/index.vue` → `doApprovalAction()` |
| 请求参数 | `{flowId, comment}` |
| 响应字段 | `data: null` |

### 3.8 撤回审批

| 项目 | 说明 |
|------|------|
| 后端接口 | `PUT /collaboration/approval/recall/{approvalId}` |
| 前端API | `recallApproval(approvalId)` |
| 调用位置 | `approval/index.vue` → `recallApproval()` |
| 请求参数 | `approvalId`（路径参数） |
| 响应字段 | `data: null` |

### 3.9 审批模板列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/approval/templates` |
| 前端API | `listFlowTemplates()` |
| 调用位置 | `edit/index.vue` → `loadFlowTemplates()`；`approval/index.vue` → `loadBaseData()` |
| 请求参数 | 无 |
| 响应字段 | `data: [{id, templateName, templateCode, description, status, nodes: [{id, nodeOrder, nodeName, approverId, approverName}]}]` |
| 字段对齐 | 前端使用 `templateName`（模板名称显示）、`nodes`（流程预览节点） |

## 4. 版本管理接口（DocVersionController）

### 4.1 版本列表

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/version/list/{fileId}` |
| 前端API | `listVersions(fileId)` |
| 调用位置 | `version/index.vue` → `loadVersionList()` |
| 请求参数 | `fileId`（路径参数，docName） |
| 响应字段 | `data: [{id, docName, versionNo, versionLabel, snapshotId, contentText, fileSize, operatorId, operatorName, remark, createTime}]` |
| 字段对齐 | 前端使用 `versionNo`（版本号）、`versionLabel`（标签）、`operatorName`（操作人）、`createTime`、`fileSize`、`contentText`（内容预览）、`remark` |

### 4.2 版本详情

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/version/{versionId}` |
| 前端API | `getVersion(versionId)` |
| 调用位置 | `version/index.vue` → `loadVersionDetail()` |
| 请求参数 | `versionId`（路径参数） |
| 响应字段 | 同4.1单条 |

### 4.3 版本对比

| 项目 | 说明 |
|------|------|
| 后端接口 | `GET /collaboration/version/compare?verId1=&verId2=` |
| 前端API | `compareVersions(verId1, verId2)` |
| 调用位置 | `version/index.vue` → `startCompare()` |
| 请求参数 | `verId1`, `verId2`（Query参数） |
| 响应字段 | `data: {oldContent, newContent, oldMeta, newMeta, diffHtml}` |
| 字段对齐 | 前端使用 `oldContent`/`newContent`（v-html渲染对比内容）、`oldMeta`/`newMeta`（版本元信息） |

### 4.4 版本回滚

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/version/rollback` |
| 前端API | `rollbackVersion(data)` |
| 调用位置 | `version/index.vue` → `doRollback()` |
| 请求参数 | `{docName, versionId}` |
| 响应字段 | `data: null` |

### 4.5 添加版本标签

| 项目 | 说明 |
|------|------|
| 后端接口 | `POST /collaboration/version/label` |
| 前端API | `addVersionLabel(data)` |
| 调用位置 | `version/index.vue` → `saveLabel()` |
| 请求参数 | `{id, versionLabel, remark}` |
| 响应字段 | `data: null` |

## 5. 字段映射汇总（Mock → 后端Domain）

| 前端旧字段（Mock） | 后端Domain字段 | 所属实体 |
|---|---|---|
| `p.name` | `p.docTitle` | BidCollabDocument |
| `f.name` | `f.docTitle` | BidCollabDocument |
| `f.id`（文件选择值） | `f.docName` | BidCollabDocument |
| `m.name/m.role/m.color/m.status` | `m`（String用户名） | List<String> |
| `comment.color` | `getUserColor(userName)` | 前端计算 |
| `comment.time` | `comment.createTime` | BidCollabComment |
| `comment.status`（'resolved'/'pending'） | `comment.status`（1/0） | BidCollabComment |
| `task.assignee` | `task.assigneeName` | BidCollabTask |
| `task.status`（'doing'/'done'等） | `task.status`（0/1/2） | BidCollabTask |
| `approval.statusText` | `statusTextMap[status]` | 前端计算 |
| `approval.applicant` | `approval.applicantName` | BidApprovalFlow |
| `approval.applyTime` | `approval.createTime` | BidApprovalFlow |
| `approval.flowNodes` | `approval.records` | BidApprovalRecord列表 |
| `node.name/node.role` | `node.nodeName/node.approverName` | BidApprovalRecord |
| `node.status/node.result` | `node.action`（'pass'/'reject'/null） | BidApprovalRecord |
| `t.name`（模板名） | `t.templateName` | BidApprovalFlowTemplate |
| `version.version` | `version.versionNo` | BidDocVersion |
| `version.label` | `version.versionLabel` | BidDocVersion |
| `version.operator` | `version.operatorName` | BidDocVersion |
| `version.time` | `version.createTime` | BidDocVersion |
| `version.size` | `version.fileSize` | BidDocVersion |

## 6. 已知风险与注意事项

1. **XSS风险**：`version/index.vue` 使用 `v-html` 渲染 `contentText` 和对比结果，后端需确保HTML内容已转义或净化
2. **WebSocket**：协同编辑的实时同步依赖 `ws://localhost:1234` 的y-websocket服务，需与Spring Boot集成部署
3. **认证集成**：当前API调用依赖若依框架的request拦截器自动附加token，后端需确保所有接口有`@PreAuthorize`注解
4. **null保护**：`approval.records` 可能为null，前端已添加 `|| []` 保护
