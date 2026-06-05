# [TASK-002]协同与审批-后端开发任务 [服务端开发][AI生成完成]

## 一、开发概述

- **模块名称**: 协同与审批（PC端）- 后端服务
- **开发日期**: 2026-06-05
- **技术栈**: Spring Boot + MyBatis + MySQL
- **构建状态**: mvn compile 成功（7个模块全部通过）

## 二、数据库变更

### 新增9张表（DDL文件: `src/server/doc/collab_approval_ddl.sql`）

| 表名 | 说明 |
|------|------|
| bid_collab_document | 协同文档表 |
| bid_collab_document_snapshot | 文档快照表 |
| bid_collab_comment | 协同批注表 |
| bid_collab_task | 协同任务表 |
| bid_doc_version | 文档版本表 |
| bid_approval_flow_template | 审批流程模板表 |
| bid_approval_node_template | 审批节点模板表 |
| bid_approval_flow | 审批流程实例表 |
| bid_approval_record | 审批记录表 |

## 三、新增文件清单

### Domain实体类（9个，位于ruoyi-system/domain）

| 文件 | 说明 |
|------|------|
| BidCollabDocument.java | 协同文档实体 |
| BidCollabDocumentSnapshot.java | 文档快照实体 |
| BidCollabComment.java | 协同批注实体 |
| BidCollabTask.java | 协同任务实体 |
| BidDocVersion.java | 文档版本实体 |
| BidApprovalFlowTemplate.java | 审批流程模板实体 |
| BidApprovalNodeTemplate.java | 审批节点模板实体 |
| BidApprovalFlow.java | 审批流程实例实体 |
| BidApprovalRecord.java | 审批记录实体 |

### Mapper接口（9个，位于ruoyi-system/mapper）

| 文件 | 说明 |
|------|------|
| BidCollabDocumentMapper.java | 文档数据层 |
| BidCollabDocumentSnapshotMapper.java | 快照数据层 |
| BidCollabCommentMapper.java | 批注数据层 |
| BidCollabTaskMapper.java | 任务数据层 |
| BidDocVersionMapper.java | 版本数据层 |
| BidApprovalFlowTemplateMapper.java | 模板数据层 |
| BidApprovalNodeTemplateMapper.java | 节点模板数据层 |
| BidApprovalFlowMapper.java | 审批流程数据层 |
| BidApprovalRecordMapper.java | 审批记录数据层 |

### Mapper XML（9个，位于ruoyi-system/resources/mapper/system）

| 文件 | 说明 |
|------|------|
| BidCollabDocumentMapper.xml | 文档SQL映射 |
| BidCollabDocumentSnapshotMapper.xml | 快照SQL映射 |
| BidCollabCommentMapper.xml | 批注SQL映射 |
| BidCollabTaskMapper.xml | 任务SQL映射 |
| BidDocVersionMapper.xml | 版本SQL映射 |
| BidApprovalFlowTemplateMapper.xml | 模板SQL映射 |
| BidApprovalNodeTemplateMapper.xml | 节点模板SQL映射 |
| BidApprovalFlowMapper.xml | 审批流程SQL映射 |
| BidApprovalRecordMapper.xml | 审批记录SQL映射 |

### Service接口（3个，位于ruoyi-system/service）

| 文件 | 说明 |
|------|------|
| ICollabEditService.java | 协同编辑服务接口 |
| IDocVersionService.java | 版本管理服务接口 |
| IApprovalFlowService.java | 审批流程服务接口 |

### Service实现（3个，位于ruoyi-system/service/impl）

| 文件 | 说明 |
|------|------|
| CollabEditServiceImpl.java | 协同编辑服务实现 |
| DocVersionServiceImpl.java | 版本管理服务实现 |
| ApprovalFlowServiceImpl.java | 审批流程服务实现 |

### Controller（3个，位于ruoyi-admin/controller/collaboration）

| 文件 | 说明 |
|------|------|
| CollabEditController.java | 协同编辑接口 |
| DocVersionController.java | 版本管理接口 |
| ApprovalFlowController.java | 审批流程接口 |

### 定时任务（1个）

| 文件 | 说明 |
|------|------|
| ApprovalTimeoutTask.java | 审批超时催办任务 |

### 文档（2个）

| 文件 | 说明 |
|------|------|
| collab_approval_ddl.sql | 数据库DDL |
| [接口文档]协同与审批后端接口.md | API接口文档 |

## 四、核心业务实现

### 4.1 协同编辑（CollabEditServiceImpl）
- 文档保存触发版本快照（saveDocument）
- 批注提交+@用户消息推送（addComment）
- 协同任务创建+待办+消息通知（addTask）
- 在线成员查询（listOnlineMembers，TODO:对接y-websocket）

### 4.2 版本管理（DocVersionServiceImpl）
- 版本历史列表查询
- 逐行文本diff差异对比（compareVersions）
- 版本回滚：获取目标快照→创建新快照→创建回滚版本记录（rollbackVersion）
- 版本标签添加

### 4.3 审批流程（ApprovalFlowServiceImpl）
- 发起审批：校验→生成单号→创建流程→创建审批记录→首节点待办+通知
- 审批通过：校验权限→更新记录→判断末节点→流转或完成
- 审批退回：校验权限→更新记录→状态退回→通知发起人
- 撤回审批：校验发起人→状态撤回→通知当前审批人
- 超时催办：扫描审批中流程→检查节点超时→推送催办通知

## 五、上下游模块集成

| 模块 | 集成方式 |
|------|---------|
| 消息中心(IBidMessageService) | 审批通知、催办通知、协同任务通知 |
| 待办任务(BidTodoTaskMapper) | 创建审批待办、协同任务待办、完成待办 |
| 项目管理(BidProject) | 关联查询项目名称 |

## 六、代码审查与修正

### find-bugs检测结果及修正

| # | 问题 | 严重度 | 修正措施 |
|---|------|--------|---------|
| 1 | Controller缺少@PreAuthorize权限注解 | 高 | 所有接口方法添加@PreAuthorize |
| 2 | @通知消息userId设为批注人而非被@用户 | 高 | 添加TODO标记，待前端对接后解析@用户名 |
| 3 | 超时计算用flow.createTime | 中 | 改用record.createTime |
| 4 | SimpleDateFormat非线程安全 | 中 | 改用java.time.LocalDate |
| 5 | Map参数get可能NPE | 低 | 改用getOrDefault |

## 七、待后续完善

1. 在线成员查询需对接y-websocket服务端
2. @用户通知需解析@用户名查询用户ID
3. 审批单号生成需改为数据库序列保证唯一性
4. 需在系统菜单管理中配置协同与审批菜单及权限
5. 需执行DDL创建9张数据库表
6. 需在定时任务管理中配置超时催办任务
