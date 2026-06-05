# [TASK-002] 协同与审批 - 后端开发任务

## 一、要做什么？

开发协同与审批模块的后端代码，包括Entity实体类、Mapper数据访问层、Service业务逻辑层、Controller接口层，以及WebSocket协同服务。

## 二、有哪些类？

### 2.1 Entity 实体类

| 类名 | 对应表 | 作用 |
|------|--------|------|
| BidCollabDocument | bid_collab_document | 协同文档实体 |
| BidCollabDocumentSnapshot | bid_collab_document_snapshot | 文档快照实体 |
| BidCollabComment | bid_collab_comment | 协同批注实体 |
| BidCollabTask | bid_collab_task | 协同任务实体 |
| BidDocVersion | bid_doc_version | 文档版本实体 |
| BidApprovalFlowTemplate | bid_approval_flow_template | 审批流程模板实体 |
| BidApprovalNodeTemplate | bid_approval_node_template | 审批节点模板实体 |
| BidApprovalFlow | bid_approval_flow | 审批流程实例实体 |
| BidApprovalRecord | bid_approval_record | 审批记录实体 |

### 2.2 DTO 数据传输对象

| 类名 | 作用 |
|------|------|
| SaveDocumentDTO | 保存文档请求参数（docName, content） |
| SubmitCommentDTO | 提交批注请求参数（docName, content, anchorIndex, anchorLength, parentId） |
| CreateTaskDTO | 创建协同任务请求参数（docName, title, assigneeId, description, deadline） |
| SubmitApprovalDTO | 发起审批请求参数（projectId, docName, templateId, description, urgentFlag） |
| ApprovalActionDTO | 审批操作请求参数（flowId, comment） |
| RollbackVersionDTO | 版本回滚请求参数（docName, versionId） |
| VersionLabelDTO | 版本标签请求参数（versionId, versionLabel, remark） |
| DiffResultDTO | 版本差异对比结果（新增行/删除行/不变行） |

### 2.3 Mapper 数据访问层

| 接口名 | 对应Entity | 作用 |
|--------|-----------|------|
| BidCollabDocumentMapper | BidCollabDocument | 协同文档CRUD |
| BidCollabDocumentSnapshotMapper | BidCollabDocumentSnapshot | 文档快照CRUD |
| BidCollabCommentMapper | BidCollabComment | 协同批注CRUD |
| BidCollabTaskMapper | BidCollabTask | 协同任务CRUD |
| BidDocVersionMapper | BidDocVersion | 文档版本CRUD |
| BidApprovalFlowTemplateMapper | BidApprovalFlowTemplate | 审批流程模板CRUD |
| BidApprovalNodeTemplateMapper | BidApprovalNodeTemplate | 审批节点模板CRUD |
| BidApprovalFlowMapper | BidApprovalFlow | 审批流程实例CRUD |
| BidApprovalRecordMapper | BidApprovalRecord | 审批记录CRUD |

### 2.4 Service 业务逻辑层

| 接口名 | 实现类 | 作用 |
|--------|--------|------|
| IBidCollabDocumentService | BidCollabDocumentServiceImpl | 协同文档与快照管理 |
| IBidDocVersionService | BidDocVersionServiceImpl | 版本管理 |
| IBidApprovalService | BidApprovalServiceImpl | 审批流程管理 |

### 2.5 Controller 接口层

| 类名 | 路径前缀 | 作用 |
|------|---------|------|
| CollabDocumentController | /collaboration/document | 协同文档接口 |
| DocVersionController | /collaboration/version | 版本管理接口 |
| ApprovalController | /collaboration/approval | 审批流程接口 |

### 2.6 WebSocket 协同服务

| 类名 | 作用 |
|------|------|
| YWebSocketServer | y-websocket协同服务，端口1234，处理Yjs文档同步与Awareness状态 |

## 三、每个类的方法及作用

### 3.1 IBidCollabDocumentService（协同文档与快照管理）

| 方法 | 作用 |
|------|------|
| saveDocument(SaveDocumentDTO) | 保存文档：查询/创建文档记录→保存快照→递增版本号→创建版本记录→更新修改人 |
| submitComment(SubmitCommentDTO) | 提交批注：校验文档→构建批注→保存→若@用户则推送消息 |
| resolveComment(Long commentId) | 标记批注为已解决 |
| listComments(String docName) | 查询文档批注列表 |
| createTask(CreateTaskDTO) | 创建任务：校验文档→校验指派人→保存任务→创建待办→推送消息 |
| completeTask(Long taskId) | 标记任务为已完成 |
| listTasks(String docName) | 查询文档任务列表 |
| listDocuments(Long projectId) | 查询项目下文档列表 |
| getDocument(String docName) | 查询文档详情 |

### 3.2 IBidDocVersionService（版本管理）

| 方法 | 作用 |
|------|------|
| listVersions(String docName) | 查询文档版本列表 |
| getVersion(Long versionId) | 查询版本详情 |
| diffVersions(Long versionId1, Long versionId2) | 版本差异对比：查询两版本→获取内容文本→执行diff→返回差异 |
| rollbackVersion(RollbackVersionDTO) | 版本回滚：查询目标版本→获取快照→恢复内容→递增版本→创建新版本记录 |
| addVersionLabel(VersionLabelDTO) | 添加版本标签：查询版本→更新标签和备注 |

### 3.3 IBidApprovalService（审批流程管理）

| 方法 | 作用 |
|------|------|
| submitApproval(SubmitApprovalDTO) | 发起审批：校验项目成员→校验文档→查询模板→生成单号→创建流程实例→创建审批记录→创建待办→推送通知 |
| passApproval(ApprovalActionDTO) | 审批通过：校验流程→校验审批人→更新记录→判断是否最后节点→通过则通知发起人+完成待办/否则推进下一节点+创建待办+推送通知 |
| rejectApproval(ApprovalActionDTO) | 审批退回：校验流程→校验审批人→更新记录→更新流程状态为已退回→通知发起人→完成待办 |
| recallApproval(Long flowId) | 撤回审批：校验流程状态→校验发起人→更新状态为已撤回→清除未处理待办→通知当前审批人 |
| listMyApproval(Long userId, Integer status) | 查询我待审批列表 |
| listSentApproval(Long applicantId) | 查询我发起的审批列表 |
| listDoneApproval(Long approverId) | 查询我已处理的审批列表 |
| getApprovalDetail(Long flowId) | 查询审批详情（含流程节点和审批记录） |
| listTemplates() | 查询审批流程模板列表 |
| getTemplateDetail(Long templateId) | 查询模板详情（含节点列表） |
| overtimeRemind() | 超时催办：查询审批中流程→检查超时→推送催办通知给审批人及上级 |

### 3.4 CollabDocumentController 接口清单

| HTTP方法 | 路径 | 作用 |
|---------|------|------|
| GET | /collaboration/document/list | 查询项目下文档列表 |
| GET | /collaboration/document/{docName} | 查询文档详情 |
| POST | /collaboration/document/save | 保存文档 |
| GET | /collaboration/comment/list | 查询批注列表 |
| POST | /collaboration/comment | 提交批注 |
| PUT | /collaboration/comment/{id}/resolve | 标记批注已解决 |
| GET | /collaboration/task/list | 查询任务列表 |
| POST | /collaboration/task | 创建任务 |
| PUT | /collaboration/task/{id}/complete | 完成任务 |

### 3.5 DocVersionController 接口清单

| HTTP方法 | 路径 | 作用 |
|---------|------|------|
| GET | /collaboration/version/list | 查询版本列表 |
| GET | /collaboration/version/{id} | 查询版本详情 |
| GET | /collaboration/version/diff | 版本差异对比 |
| POST | /collaboration/version/rollback | 版本回滚 |
| PUT | /collaboration/version/label | 添加版本标签 |

### 3.6 ApprovalController 接口清单

| HTTP方法 | 路径 | 作用 |
|---------|------|------|
| POST | /collaboration/approval | 发起审批 |
| POST | /collaboration/approval/pass | 审批通过 |
| POST | /collaboration/approval/reject | 审批退回 |
| PUT | /collaboration/approval/{id}/recall | 撤回审批 |
| GET | /collaboration/approval/mine | 我待审批列表 |
| GET | /collaboration/approval/sent | 我发起的审批列表 |
| GET | /collaboration/approval/done | 我已处理的审批列表 |
| GET | /collaboration/approval/{id} | 审批详情 |
| GET | /collaboration/approval/templates | 审批模板列表 |
| GET | /collaboration/approval/template/{id} | 模板详情 |

### 3.7 已有可复用资源（引用，不新建）

| 资源 | 复用方式 |
|------|---------|
| BaseController | 所有Controller继承 |
| AjaxResult | 所有接口返回 |
| TableDataInfo | 列表接口返回 |
| SecurityUtils | 获取当前登录用户 |
| IBidMessageService | 审批通知/催办通知推送 |
| BidTodoTaskMapper | 审批待办/协同待办创建与更新 |
| BidProjectMapper | 项目查询 |
| BidProjectMemberMapper | 项目成员校验 |
