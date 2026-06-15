# 协同与审批（PC端） 详细设计

## 一、概述与变更说明

### 1.1 现状

当前系统基于RuoYi-Vue框架，已有项目管理（BidProject）、消息中心（BidUserMessage）、待办任务（BidTodoTask）模块。**无协同编辑、版本管理、审批流程相关的表、接口和页面**。前端已有3个Vue页面（协同编辑、版本管理、审批流程）和6个组件，均为Mock模式，需对接真实后端接口。

### 1.2 已有可复用资源

| 资源 | 说明 | 复用方式 |
|------|------|---------|
| BaseController | 提供分页、响应封装、获取登录用户 | 所有Controller继承（引用） |
| AjaxResult | 统一响应格式 | 所有接口返回（引用） |
| TableDataInfo | 分页响应格式 | 列表接口返回（引用） |
| SecurityUtils | 获取当前登录用户 | 操作人记录（引用） |
| IBidMessageService | 业务消息写入 | 审批通知/催办通知推送（引用） |
| BidUserMessage | 消息实体 | 审批/协同消息载体（引用） |
| BidTodoTaskMapper | 待办任务CRUD | 审批待办/协同待办创建（引用） |
| BidProjectMapper | 项目查询 | 协同文件关联项目（引用） |
| BidProjectMemberMapper | 项目成员校验 | 数据权限校验（引用） |
| 前端collaboration/index.js | 已有API接口定义 | 替换为真实后端调用（修改） |
| 前端3个Vue页面+6组件 | 已有完整页面和交互 | 对接真实接口（修改） |

### 1.3 本次新增范围

| 层 | 新增内容 | 理由 |
|----|---------|------|
| 数据库 | 8张业务表 | 无现有表可复用 |
| Domain | 8个实体类 | 对应8张新表 |
| Mapper | 8个Mapper接口+XML | 对应8个实体 |
| Service | 3个IService+Impl | 按协同编辑/版本管理/审批流程划分 |
| Controller | 3个Controller | 对应3个页面 |
| WebSocket | y-websocket协同服务 | 协同编辑实时同步 |
| 前端API | 替换mock为真实调用 | 后端开发完成后对接 |

## 二、数据库设计

### 2.1 表清单

| 表名 | 说明 | 状态 |
|------|------|------|
| bid_collab_document | 协同文档表 | <span style="color:red">（新增）</span> |
| bid_collab_document_snapshot | 文档快照表 | <span style="color:red">（新增）</span> |
| bid_collab_comment | 协同批注表 | <span style="color:red">（新增）</span> |
| bid_collab_task | 协同任务表 | <span style="color:red">（新增）</span> |
| bid_doc_version | 文档版本表 | <span style="color:red">（新增）</span> |
| bid_approval_flow_template | 审批流程模板表 | <span style="color:red">（新增）</span> |
| bid_approval_node_template | 审批节点模板表 | <span style="color:red">（新增）</span> |
| bid_approval_flow | 审批流程实例表 | <span style="color:red">（新增）</span> |
| bid_approval_record | 审批记录表 | <span style="color:red">（新增）</span> |

### 2.2 完整DDL

```sql
-- ============================================================
-- 协同与审批模块 DDL
-- ============================================================

-- 1. 协同文档表
CREATE TABLE `bid_collab_document` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        varchar(128) NOT NULL                COMMENT '文档唯一标识（对应Yjs room名）',
  `doc_title`       varchar(255) DEFAULT NULL            COMMENT '文档显示标题',
  `doc_type`        varchar(32)  DEFAULT 'docx'          COMMENT '文档类型：docx/xlsx/pdf',
  `project_id`      bigint       DEFAULT NULL            COMMENT '关联项目ID',
  `current_version` int          NOT NULL DEFAULT 1      COMMENT '当前版本号',
  `created_by`      varchar(64)  DEFAULT ''              COMMENT '创建人',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by`      varchar(64)  DEFAULT ''              COMMENT '最后修改人',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `del_flag`        char(1)      DEFAULT '0'             COMMENT '删除标志（0=存在 2=删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_name` (`doc_name`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同文档表';

-- 2. 文档快照表
CREATE TABLE `bid_collab_document_snapshot` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        varchar(128) NOT NULL                COMMENT '文档唯一标识',
  `snapshot_data`   longblob     NOT NULL                COMMENT 'Yjs文档快照（二进制）',
  `version`         int          DEFAULT 1               COMMENT '快照版本号',
  `created_time`    datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '快照时间',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_doc_version` (`doc_name`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档快照表';

-- 3. 协同批注表
CREATE TABLE `bid_collab_comment` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        varchar(128) NOT NULL                COMMENT '文档唯一标识',
  `user_id`         bigint       NOT NULL                COMMENT '批注人用户ID',
  `user_name`       varchar(64)  NOT NULL                COMMENT '批注人姓名',
  `content`         text         NOT NULL                COMMENT '批注内容',
  `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0待解决 1已解决',
  `anchor_index`    int          DEFAULT NULL            COMMENT '锚定位置（Quill index）',
  `anchor_length`   int          DEFAULT NULL            COMMENT '锚定范围长度',
  `parent_id`       bigint       DEFAULT NULL            COMMENT '父批注ID（用于回复）',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`        char(1)      DEFAULT '0'             COMMENT '删除标志（0=存在 2=删除）',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同批注表';

-- 4. 协同任务表
CREATE TABLE `bid_collab_task` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        varchar(128) NOT NULL                COMMENT '文档唯一标识',
  `title`           varchar(200) NOT NULL                COMMENT '任务标题',
  `assignee_id`     bigint       NOT NULL                COMMENT '指派人用户ID',
  `assignee_name`   varchar(64)  NOT NULL                COMMENT '指派人姓名',
  `creator_id`      bigint       NOT NULL                COMMENT '创建人用户ID',
  `description`     varchar(500) DEFAULT NULL            COMMENT '任务说明',
  `deadline`        datetime     DEFAULT NULL            COMMENT '截止时间',
  `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0待处理 1已完成 2已逾期',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`        char(1)      DEFAULT '0'             COMMENT '删除标志（0=存在 2=删除）',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_assignee` (`assignee_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同任务表';

-- 5. 文档版本表
CREATE TABLE `bid_doc_version` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        varchar(128) NOT NULL                COMMENT '文档唯一标识',
  `version_no`      int          NOT NULL                COMMENT '版本号',
  `version_label`   varchar(100) DEFAULT NULL            COMMENT '版本标签（如：提交审批版、终稿）',
  `snapshot_id`     bigint       DEFAULT NULL            COMMENT '关联快照ID',
  `content_text`    longtext     DEFAULT NULL            COMMENT '版本内容文本（用于diff对比）',
  `file_size`       varchar(20)  DEFAULT NULL            COMMENT '文件大小',
  `operator_id`     bigint       DEFAULT NULL            COMMENT '操作人用户ID',
  `operator_name`   varchar(64)  DEFAULT NULL            COMMENT '操作人姓名',
  `remark`          varchar(500) DEFAULT NULL            COMMENT '版本备注',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_doc_version` (`doc_name`, `version_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档版本表';

-- 6. 审批流程模板表
CREATE TABLE `bid_approval_flow_template` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name`   varchar(100) NOT NULL                COMMENT '模板名称',
  `template_code`   varchar(50)  NOT NULL                COMMENT '模板编码（唯一）',
  `description`     varchar(500) DEFAULT NULL            COMMENT '模板说明',
  `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0启用 1停用',
  `create_by`       varchar(64)  DEFAULT ''              COMMENT '创建人',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`       varchar(64)  DEFAULT ''              COMMENT '更新人',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程模板表';

-- 7. 审批节点模板表
CREATE TABLE `bid_approval_node_template` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_id`     bigint       NOT NULL                COMMENT '关联模板ID',
  `node_order`      int          NOT NULL                COMMENT '节点顺序（从1开始）',
  `node_name`       varchar(100) NOT NULL                COMMENT '节点名称',
  `approver_type`   varchar(20)  NOT NULL                COMMENT '审批人类型：user指定用户/role指定角色/dept_head部门负责人',
  `approver_id`     bigint       DEFAULT NULL            COMMENT '审批人ID（用户ID/角色ID/部门ID）',
  `timeout_hours`   int          DEFAULT NULL            COMMENT ' 超时时间（小时），null不限',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点模板表';

-- 8. 审批流程实例表
CREATE TABLE `bid_approval_flow` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_no`         varchar(50)  NOT NULL                COMMENT '审批单号（SP-年份-序号）',
  `template_id`     bigint       DEFAULT NULL            COMMENT '关联模板ID',
  `title`           varchar(200) NOT NULL                COMMENT '审批标题',
  `description`     text         DEFAULT NULL            COMMENT '审批说明',
  `doc_name`        varchar(128) DEFAULT NULL            COMMENT '关联文档标识',
  `project_id`      bigint       DEFAULT NULL            COMMENT '关联项目ID',
  `applicant_id`    bigint       NOT NULL                COMMENT '发起人用户ID',
  `applicant_name`  varchar(64)  DEFAULT NULL            COMMENT '发起人姓名',
  `current_node`    int          DEFAULT 1               COMMENT '当前节点序号',
  `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0审批中 1已通过 2已退回 3已撤回',
  `urgent_flag`     tinyint      DEFAULT 0               COMMENT '加急标志：0普通 1加急',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '发起时间',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flow_no` (`flow_no`),
  KEY `idx_applicant` (`applicant_id`, `status`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程实例表';

-- 9. 审批记录表
CREATE TABLE `bid_approval_record` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_id`         bigint       NOT NULL                COMMENT '关联审批流程ID',
  `node_order`      int          NOT NULL                COMMENT '节点序号',
  `node_name`       varchar(100) DEFAULT NULL            COMMENT '节点名称',
  `approver_id`     bigint       NOT NULL                COMMENT '审批人用户ID',
  `approver_name`   varchar(64)  DEFAULT NULL            COMMENT '审批人姓名',
  `action`          varchar(20)  DEFAULT NULL            COMMENT '审批动作：pass通过/reject退回/recall撤回',
  `comment`         varchar(500) DEFAULT NULL            COMMENT '审批意见',
  `action_time`     datetime     DEFAULT NULL            COMMENT '审批时间',
  `timeout_reminded` tinyint     DEFAULT 0               COMMENT '是否已催办：0未催办 1已催办',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_flow_id` (`flow_id`),
  KEY `idx_approver` (`approver_id`, `action`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';
```

## 三、后端类设计

### 3.1 Domain层

| 类名 | 对应表 | 状态 |
|------|--------|------|
| BidCollabDocument | bid_collab_document | <span style="color:red">（新增）</span> |
| BidCollabDocumentSnapshot | bid_collab_document_snapshot | <span style="color:red">（新增）</span> |
| BidCollabComment | bid_collab_comment | <span style="color:red">（新增）</span> |
| BidCollabTask | bid_collab_task | <span style="color:red">（新增）</span> |
| BidDocVersion | bid_doc_version | <span style="color:red">（新增）</span> |
| BidApprovalFlowTemplate | bid_approval_flow_template | <span style="color:red">（新增）</span> |
| BidApprovalNodeTemplate | bid_approval_node_template | <span style="color:red">（新增）</span> |
| BidApprovalFlow | bid_approval_flow | <span style="color:red">（新增）</span> |
| BidApprovalRecord | bid_approval_record | <span style="color:red">（新增）</span> |

### 3.2 Mapper层

| 接口名 | 核心方法 | 状态 |
|--------|---------|------|
| BidCollabDocumentMapper | insertDocument/selectByDocName/selectByProjectId/updateVersion/deleteDocument | <span style="color:red">（新增）</span> |
| BidCollabDocumentSnapshotMapper | insertSnapshot/selectByDocName/selectByDocNameAndVersion | <span style="color:red">（新增）</span> |
| BidCollabCommentMapper | insertComment/selectByDocName/updateStatus/deleteComment | <span style="color:red">（新增）</span> |
| BidCollabTaskMapper | insertTask/selectByDocName/updateStatus/selectByAssignee | <span style="color:red">（新增）</span> |
| BidDocVersionMapper | insertVersion/selectByDocName/selectByVersionId/updateLabel | <span style="color:red">（新增）</span> |
| BidApprovalFlowTemplateMapper | insertTemplate/selectAll/selectById/updateStatus | <span style="color:red">（新增）</span> |
| BidApprovalNodeTemplateMapper | insertBatch/selectByTemplateId | <span style="color:red">（新增）</span> |
| BidApprovalFlowMapper | insertFlow/selectById/selectByApplicant/selectByApprover/updateStatus/updateCurrentNode | <span style="color:red">（新增）</span> |
| BidApprovalRecordMapper | insertRecord/selectByFlowId/selectPendingByApprover/updateAction | <span style="color:red">（新增）</span> |

### 3.3 Service层

| 接口名 | 核心方法 | 状态 |
|--------|---------|------|
| ICollabEditService | createDocument/listDocuments/saveDocument/listComments/addComment/resolveComment/listTasks/addTask/listOnlineMembers | <span style="color:red">（新增）</span> |
| IDocVersionService | listVersions/getVersion/compareVersions/rollbackVersion/addVersionLabel | <span style="color:red">（新增）</span> |
| IApprovalFlowService | createApproval/listMyApprovals/listSentApprovals/listDoneApprovals/getApproval/passApproval/rejectApproval/recallApproval/listTemplates | <span style="color:red">（新增）</span> |
| IBidMessageService | createMessage | （引用） |
| IBidProjectService | getProjectDetail/getProjectMembers | （引用） |

### 3.4 Controller层

| 类名 | 路由前缀 | 状态 |
|------|---------|------|
| CollabEditController | /collaboration | <span style="color:red">（新增）</span> |
| DocVersionController | /collaboration/version | <span style="color:red">（新增）</span> |
| ApprovalFlowController | /collaboration/approval | <span style="color:red">（新增）</span> |
| BidProjectController | /project | （引用） |
| MessageController | /message | （引用） |

## 四、接口设计

### 4.1 协同编辑接口（CollabEditController）

| 序号 | 方法 | 路径 | 说明 | 权限标识 | 状态 |
|------|------|------|------|---------|------|
| 1 | GET | /collaboration/project/list | 获取项目列表 | collaboration:edit:list | <span style="color:red">（新增）</span> |
| 2 | GET | /collaboration/file/list/{projectId} | 获取项目下文件列表 | collaboration:edit:list | <span style="color:red">（新增）</span> |
| 3 | GET | /collaboration/member/online/{docName} | 获取在线成员列表（保留兼容，固定返回空；**在线人数由前端 WebSocket Awareness 维护**） | collaboration:edit:list | <span style="color:yellow">（保留，前端不调用）</span> |
| 4 | GET | /collaboration/comment/list/{docName} | 获取评论批注列表 | collaboration:comment:list | <span style="color:red">（新增）</span> |
| 5 | POST | /collaboration/comment | 提交评论批注 | collaboration:comment:add | <span style="color:red">（新增）</span> |
| 6 | PUT | /collaboration/comment/resolve/{id} | 标记评论为已解决 | collaboration:comment:edit | <span style="color:red">（新增）</span> |
| 7 | GET | /collaboration/task/list/{docName} | 获取协同任务列表 | collaboration:task:list | <span style="color:red">（新增）</span> |
| 8 | POST | /collaboration/task | 创建协同任务 | collaboration:task:add | <span style="color:red">（新增）</span> |
| 9 | POST | /collaboration/document/save | 保存文档（触发版本快照） | collaboration:edit:edit | <span style="color:red">（新增）</span> |

### 4.2 版本管理接口（DocVersionController）

| 序号 | 方法 | 路径 | 说明 | 权限标识 | 状态 |
|------|------|------|------|---------|------|
| 1 | GET | /collaboration/version/list/{docName} | 获取版本历史列表 | collaboration:version:list | <span style="color:red">（新增）</span> |
| 2 | GET | /collaboration/version/{id} | 获取版本详情 | collaboration:version:list | <span style="color:red">（新增）</span> |
| 3 | GET | /collaboration/version/compare | 版本差异对比 | collaboration:version:list | <span style="color:red">（新增）</span> |
| 4 | POST | /collaboration/version/rollback | 回滚至指定版本 | collaboration:version:rollback | <span style="color:red">（新增）</span> |
| 5 | POST | /collaboration/version/label | 添加版本标签 | collaboration:version:label | <span style="color:red">（新增）</span> |

### 4.3 审批流程接口（ApprovalFlowController）

| 序号 | 方法 | 路径 | 说明 | 权限标识 | 状态 |
|------|------|------|------|---------|------|
| 1 | GET | /collaboration/approval/mine | 待我审批列表 | collaboration:approval:list | <span style="color:red">（新增）</span> |
| 2 | GET | /collaboration/approval/sent | 我发起的审批列表 | collaboration:approval:list | <span style="color:red">（新增）</span> |
| 3 | GET | /collaboration/approval/done | 已处理审批列表 | collaboration:approval:list | <span style="color:red">（新增）</span> |
| 4 | GET | /collaboration/approval/{id} | 审批详情 | collaboration:approval:list | <span style="color:red">（新增）</span> |
| 5 | POST | /collaboration/approval | 发起审批 | collaboration:approval:add | <span style="color:red">（新增）</span> |
| 6 | POST | /collaboration/approval/pass | 审批通过 | collaboration:approval:pass | <span style="color:red">（新增）</span> |
| 7 | POST | /collaboration/approval/reject | 审批退回 | collaboration:approval:reject | <span style="color:red">（新增）</span> |
| 8 | PUT | /collaboration/approval/recall/{id} | 撤回审批 | collaboration:approval:recall | <span style="color:red">（新增）</span> |
| 9 | GET | /collaboration/approval/templates | 审批流程模板列表 | collaboration:approval:list | <span style="color:red">（新增）</span> |

### 4.4 关键接口参数说明

**POST /collaboration/comment（提交批注）**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| docName | String | 是 | 文档唯一标识 |
| content | String | 是 | 批注内容 |
| anchorIndex | Integer | 否 | 锚定位置 |
| anchorLength | Integer | 否 | 锚定范围长度 |
| parentId | Long | 否 | 父批注ID（回复时传入） |

**POST /collaboration/approval（发起审批）**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| projectId | Long | 是 | 所属项目ID |
| docName | String | 是 | 审批文件标识 |
| templateId | Long | 是 | 审批流程模板ID |
| description | String | 是 | 审批说明 |
| urgentFlag | Integer | 否 | 加急标志（0普通/1加急） |

**POST /collaboration/approval/pass（审批通过）**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| flowId | Long | 是 | 审批流程ID |
| comment | String | 是 | 审批意见 |

**POST /collaboration/version/rollback（版本回滚）**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| docName | String | 是 | 文档标识 |
| versionId | Long | 是 | 目标版本ID |

## 五、核心业务伪代码

### 5.1 保存文档（触发版本快照）

```
输入：文档标识、文档内容
输出：保存结果

1. 根据docName查询文档记录
   - 不存在 → 创建新文档记录
2. 保存文档快照（Yjs二进制数据）
3. 递增文档当前版本号
4. 创建版本记录（版本号、操作人、快照ID）
5. 更新文档最后修改人和修改时间
6. 返回成功
```

### 5.2 提交评论批注

```
输入：文档标识、批注内容、锚定位置
输出：批注ID

1. 校验文档是否存在
2. 构建批注实体，状态=待解决
3. 保存批注记录
4. 若批注中@了用户 → 调用IBidMessageService推送协同消息
5. 返回批注ID
```

### 5.3 创建协同任务

```
输入：文档标识、任务标题、指派人、截止时间
输出：任务ID

1. 校验文档是否存在
2. 校验指派人是否为项目成员
3. 构建任务实体，状态=待处理
4. 保存任务记录
5. 调用BidTodoTaskMapper为指派人创建待办
6. 调用IBidMessageService推送协同任务消息
7. 返回任务ID
```

### 5.4 发起审批

```
输入：项目ID、文档标识、模板ID、审批说明
输出：审批单号

1. 校验项目存在且当前用户为项目成员
2. 校验文档存在
3. 查询审批流程模板及节点模板列表
4. 生成审批单号（SP-年份-序号）
5. 创建审批流程实例，状态=审批中，当前节点=1
6. 根据模板节点创建审批记录（每个节点一条，待处理）
7. 为第一个节点的审批人创建待办任务
8. 调用IBidMessageService推送审批通知给第一个节点审批人
9. 返回审批单号
```

### 5.5 审批通过

```
输入：审批流程ID、审批意见
输出：处理结果

1. 查询审批流程实例
   - 不存在 → 返回错误
   - 状态非"审批中" → 返回错误
2. 查询当前节点的审批记录
   - 当前用户非该节点审批人 → 返回错误
3. 更新审批记录：动作=通过，意见，审批时间
4. 判断是否为最后一个节点
   - 是 → 更新流程状态为"已通过"
          → 调用IBidMessageService通知发起人审批结果
          → 完成该审批人的待办任务
   - 否 → 更新流程当前节点序号+1
          → 为下一节点审批人创建待办任务
          → 调用IBidMessageService推送审批通知给下一节点审批人
          → 完成当前审批人的待办任务
5. 返回成功
```

### 5.6 审批退回

```
输入：审批流程ID、审批意见
输出：处理结果

1. 查询审批流程实例
   - 不存在 → 返回错误
   - 状态非"审批中" → 返回错误
2. 查询当前节点的审批记录
   - 当前用户非该节点审批人 → 返回错误
3. 更新审批记录：动作=退回，意见，审批时间
4. 更新流程状态为"已退回"
5. 调用IBidMessageService通知发起人审批退回
6. 完成该审批人的待办任务
7. 返回成功
```

### 5.7 撤回审批

```
输入：审批流程ID
输出：撤回结果

1. 查询审批流程实例
   - 不存在 → 返回错误
   - 状态非"审批中" → 返回错误"仅审批中的流程可撤回"
   - 当前用户非发起人 → 返回错误
2. 更新流程状态为"已撤回"
3. 清除所有未处理审批节点的待办任务
4. 调用IBidMessageService通知当前节点审批人流程已撤回
5. 返回成功
```

### 5.8 版本差异对比

```
输入：版本ID1、版本ID2
输出：差异内容

1. 查询两个版本记录
   - 任一不存在 → 返回错误
2. 获取两个版本的内容文本
3. 执行文本diff算法，生成差异结果（新增行/删除行/不变行）
4. 返回差异内容
```

### 5.9 版本回滚

```
输入：文档标识、目标版本ID
输出：回滚结果

1. 查询目标版本记录
   - 不存在 → 返回错误
2. 获取目标版本的快照数据
3. 将快照数据恢复为当前文档内容
4. 递增版本号，创建新版本记录（标记为回滚操作）
5. 更新文档当前版本号
6. 返回成功
```

### 5.10 添加版本标签

```
输入：版本ID、标签名称、备注
输出：操作结果

1. 查询版本记录
   - 不存在 → 返回错误
2. 更新版本标签和备注
3. 返回成功
```

### 5.11 超时催办（定时任务）

```
1. 查询所有状态为"审批中"的审批流程
2. 遍历每个流程：
   a. 查询当前节点审批记录
   b. 检查是否超过节点设定的超时时间
   c. 若超时且未催办：
      - 更新审批记录催办标志为"已催办"
      - 调用IBidMessageService推送催办通知给审批人
      - 调用IBidMessageService推送催办通知给审批人上级
3. 返回催办数量
```

## 六、前端对接说明

### 6.1 API文件变更

| 文件 | 变更类型 | 说明 |
|------|---------|------|
| src/api/collaboration/index.js | <span style="color:yellow">（修改）</span> | 替换所有mock方法为真实request调用 |

**修改内容**：所有接口已定义真实URL路径，仅需移除mock数据引用，确保后端接口联调即可。当前API路径与后端Controller路径完全对应，无需修改URL。

### 6.2 页面文件变更

| 文件 | 变更类型 | 说明 |
|------|---------|------|
| src/components/CollabEditor/index.vue | <span style="color:yellow">（修改）</span> | WebSocket连接、Awareness用户信息同步、emit `members-change` 推送在线成员 |
| src/views/collaboration/edit/index.vue | <span style="color:yellow">（修改）</span> | 监听 `members-change` 更新 `onlineMembers`；移除对 `listOnlineMembers` 接口调用 |
| src/views/collaboration/version/index.vue | <span style="color:yellow">（修改）</span> | 移除mock数据引用，对接版本管理接口 |
| src/views/collaboration/approval/index.vue | <span style="color:yellow">（修改）</span> | 移除mock数据引用，对接审批流程接口 |
| src/components/collaboration/ApprovalRow.vue | <span style="color:yellow">（修改）</span> | 对接审批状态字段 |
| src/components/collaboration/CommentItem.vue | <span style="color:yellow">（修改）</span> | 对接批注状态字段 |
| src/components/collaboration/TaskItem.vue | <span style="color:yellow">（修改）</span> | 对接任务状态字段 |
| src/components/collaboration/VersionItem.vue | <span style="color:yellow">（修改）</span> | 对接版本字段 |
| src/components/collaboration/FlowChart.vue | <span style="color:yellow">（修改）</span> | 对接审批节点数据 |
| src/components/collaboration/CollabToolbar.vue | <span style="color:yellow">（修改）</span> | 对接项目/文件列表接口 |

### 6.3 字段映射对照

**审批列表字段映射**：

| 前端字段(mock) | 后端字段 | 说明 |
|---------------|---------|------|
| id | id | 审批流程ID |
| title | title | 审批标题 |
| status | status | 状态(0审批中/1已通过/2已退回/3已撤回) |
| applicant | applicantName | 发起人 |
| applyTime | createTime | 发起时间 |
| file | docName | 关联文件 |
| projectName | - | 需关联bid_project查询 |

**版本列表字段映射**：

| 前端字段(mock) | 后端字段 | 说明 |
|---------------|---------|------|
| id | id | 版本ID |
| version | versionNo | 版本号 |
| label | versionLabel | 版本标签 |
| operator | operatorName | 操作人 |
| time | createTime | 保存时间 |
| size | fileSize | 文件大小 |
| remark | remark | 版本备注 |

### 6.4 WebSocket协同编辑集成

协同编辑页面需集成Yjs + y-websocket客户端：

| 配置项 | 值 | 说明 |
|--------|---|------|
| WebSocket地址 | ws://localhost:1234 | y-websocket协同服务 |
| 文档标识 | docName | 与bid_collab_document.doc_name对应 |
| 用户信息 | nickName/name + color | 连接成功后写入 Awareness `user` 字段 |
| 编辑器 | Quill 1.3.7 | 富文本编辑器（必须此版本） |

**在线人数与成员列表（2026-06-12 修订）**

| 展示位置 | 数据绑定 | 更新时机 |
|---------|---------|---------|
| 工具栏「在线：N人」 | `onlineMembers.length` | Awareness `change` 事件 |
| 底部状态栏「N人在线协同」 | `onlineMembers.length` | 同上 |
| 在线成员面板 | `onlineMembers` 数组 | 同上 |
| CollabToolbar 头像区 | `members` prop | 同上 |

**数据流**：CollabEditor 连接 WS → `setLocalStateField('user', {name, color})` → `awareness.on('change')` → `emit('members-change', names)` → edit/index.vue 更新 `onlineMembers`。在线状态为会话级数据，**不落库**；`GET /collaboration/member/online/{docName}` 保留兼容但前端不调用。断连时清空人数显示 0。

### 6.5 菜单配置

需在系统菜单管理中配置：

```
协同与审批（一级菜单，路径：/collaboration，图标：editor，排序：2）
├── 协同编辑（/collaboration/edit，组件：collaboration/edit/index，权限：collaboration:edit:list）
├── 版本管理（/collaboration/version，组件：collaboration/version/index，权限：collaboration:version:list）
└── 审批流程（/collaboration/approval，组件：collaboration/approval/index，权限：collaboration:approval:list）
```

## 七、上下游模块关联

| 关联模块 | 关联接口 | 调用方向 | 说明 |
|---------|---------|---------|------|
| 项目管理 | GET /project/{id} | 协同→项目 | 获取项目信息关联文档 |
| 项目管理 | GET /project/{id}/members | 协同→项目 | 校验项目成员权限 |
| 消息中心 | IBidMessageService.createMessage | 协同/审批→消息 | 推送审批通知、催办通知、协同任务通知 |
| 待办任务 | BidTodoTaskMapper.insertTask | 审批→待办 | 创建审批待办、协同任务待办 |
| 待办任务 | BidTodoTaskMapper.updateStatus | 审批→待办 | 审批完成时更新待办状态 |
| 定时任务 | 超时催办Job | 定时→审批 | 扫描超时审批节点推送催办 |
| y-websocket | ws://localhost:1234 | 前端→协同服务 | Quill+Yjs实时协同编辑 |
