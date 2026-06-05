# [TASK-004] 协同与审批 - 前后端对接任务

## 一、要做什么？

将前端已有的3个Vue页面和6个组件从Mock模式切换为对接真实后端接口，集成WebSocket协同编辑服务。

## 二、有哪些页面/组件/接口？

### 2.1 需要对接的页面

| 页面文件 | 作用 | 对接内容 |
|---------|------|---------|
| src/views/collaboration/edit/index.vue | 协同编辑页面 | 移除mock数据，对接文档/批注/任务接口，WebSocket连接协同服务 |
| src/views/collaboration/version/index.vue | 版本管理页面 | 移除mock数据，对接版本列表/差异对比/回滚/标签接口 |
| src/views/collaboration/approval/index.vue | 审批流程页面 | 移除mock数据，对接审批列表/详情/通过/退回/撤回接口 |

### 2.2 需要对接的组件

| 组件文件 | 作用 | 对接内容 |
|---------|------|---------|
| src/components/collaboration/ApprovalRow.vue | 审批行组件 | 对接审批状态字段（status→0审批中/1已通过/2已退回/3已撤回） |
| src/components/collaboration/CommentItem.vue | 批注项组件 | 对接批注状态字段（status→0待解决/1已解决） |
| src/components/collaboration/TaskItem.vue | 任务项组件 | 对接任务状态字段（status→0待处理/1已完成/2已逾期） |
| src/components/collaboration/VersionItem.vue | 版本项组件 | 对接版本字段（versionNo, versionLabel, operatorName, createTime, fileSize） |
| src/components/collaboration/FlowChart.vue | 审批流程图组件 | 对接审批节点数据（nodeOrder, nodeName, approverName, action, comment） |
| src/components/collaboration/CollabToolbar.vue | 协同工具栏组件 | 对接项目/文件列表接口 |

### 2.3 API文件变更

| 文件 | 变更内容 |
|------|---------|
| src/api/collaboration/index.js | 替换所有mock方法为真实request调用，URL路径与后端Controller路径完全对应 |

### 2.4 字段映射对照

**审批列表字段映射**

| 前端字段(mock) | 后端字段 | 说明 |
|---------------|---------|------|
| id | id | 审批流程ID |
| title | title | 审批标题 |
| status | status | 状态(0审批中/1已通过/2已退回/3已撤回) |
| applicant | applicantName | 发起人 |
| applyTime | createTime | 发起时间 |
| file | docName | 关联文件 |
| projectName | - | 需关联bid_project查询 |

**版本列表字段映射**

| 前端字段(mock) | 后端字段 | 说明 |
|---------------|---------|------|
| id | id | 版本ID |
| version | versionNo | 版本号 |
| label | versionLabel | 版本标签 |
| operator | operatorName | 操作人 |
| time | createTime | 保存时间 |
| size | fileSize | 文件大小 |
| remark | remark | 版本备注 |

### 2.5 WebSocket协同编辑集成

| 配置项 | 值 | 说明 |
|--------|---|------|
| WebSocket地址 | ws://localhost:1234 | y-websocket协同服务 |
| 文档标识 | docName | 与bid_collab_document.doc_name对应 |
| 用户信息 | userId + userName | 用于Awareness状态同步 |
| 编辑器 | Quill 1.3.7 | 富文本编辑器（必须此版本） |
