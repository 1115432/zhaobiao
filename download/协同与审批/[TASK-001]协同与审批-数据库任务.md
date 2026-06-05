# [TASK-001] 协同与审批 - 数据库任务

## 一、要做什么？

创建协同与审批模块所需的9张业务表，执行DDL建表语句，并初始化审批流程模板数据。

## 二、有哪些表？

| 序号 | 表名 | 说明 |
|------|------|------|
| 1 | bid_collab_document | 协同文档表 |
| 2 | bid_collab_document_snapshot | 文档快照表 |
| 3 | bid_collab_comment | 协同批注表 |
| 4 | bid_collab_task | 协同任务表 |
| 5 | bid_doc_version | 文档版本表 |
| 6 | bid_approval_flow_template | 审批流程模板表 |
| 7 | bid_approval_node_template | 审批节点模板表 |
| 8 | bid_approval_flow | 审批流程实例表 |
| 9 | bid_approval_record | 审批记录表 |

## 三、DDL建表语句

### 1. 协同文档表

```sql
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
```

### 2. 文档快照表

```sql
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
```

### 3. 协同批注表

```sql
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
```

### 4. 协同任务表

```sql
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
```

### 5. 文档版本表

```sql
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
```

### 6. 审批流程模板表

```sql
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
```

### 7. 审批节点模板表

```sql
CREATE TABLE `bid_approval_node_template` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_id`     bigint       NOT NULL                COMMENT '关联模板ID',
  `node_name`       varchar(100) NOT NULL                COMMENT '节点名称',
  `node_order`      int          NOT NULL                COMMENT '节点顺序',
  `approver_role`   varchar(50)  DEFAULT NULL            COMMENT '审批人角色标识',
  `approver_user_id` bigint     DEFAULT NULL             COMMENT '指定审批人用户ID',
  `timeout_hours`   int          DEFAULT NULL            COMMENT '超时时间（小时）',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点模板表';
```

### 8. 审批流程实例表

```sql
CREATE TABLE `bid_approval_flow` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_no`         varchar(50)  NOT NULL                COMMENT '审批单号（SP-年份-序号）',
  `title`           varchar(200) DEFAULT NULL            COMMENT '审批标题',
  `project_id`      bigint       DEFAULT NULL            COMMENT '关联项目ID',
  `doc_name`        varchar(128) DEFAULT NULL            COMMENT '关联文档标识',
  `template_id`     bigint       DEFAULT NULL            COMMENT '审批流程模板ID',
  `applicant_id`    bigint       DEFAULT NULL            COMMENT '发起人用户ID',
  `applicant_name`  varchar(64)  DEFAULT NULL            COMMENT '发起人姓名',
  `description`     varchar(500) DEFAULT NULL            COMMENT '审批说明',
  `urgent_flag`     tinyint      DEFAULT 0               COMMENT '加急标志（0普通/1加急）',
  `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0审批中 1已通过 2已退回 3已撤回',
  `current_node`    int          DEFAULT 1               COMMENT '当前节点序号',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flow_no` (`flow_no`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_applicant` (`applicant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程实例表';
```

### 9. 审批记录表

```sql
CREATE TABLE `bid_approval_record` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `flow_id`         bigint       NOT NULL                COMMENT '审批流程ID',
  `node_order`      int          NOT NULL                COMMENT '节点序号',
  `node_name`       varchar(100) DEFAULT NULL            COMMENT '节点名称',
  `approver_id`     bigint       DEFAULT NULL            COMMENT '审批人用户ID',
  `approver_name`   varchar(64)  DEFAULT NULL            COMMENT '审批人姓名',
  `action`          tinyint      DEFAULT NULL             COMMENT '操作：0待处理 1通过 2退回',
  `comment`         varchar(500) DEFAULT NULL            COMMENT '审批意见',
  `action_time`     datetime     DEFAULT NULL            COMMENT '审批时间',
  `remind_flag`     tinyint      DEFAULT 0               COMMENT '催办标志：0未催办 1已催办',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_flow_id` (`flow_id`),
  KEY `idx_approver` (`approver_id`, `action`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';
```

## 四、初始化数据

### 审批流程模板初始数据

```sql
-- 标准投标文件审批（3节点）
INSERT INTO `bid_approval_flow_template` (`id`, `template_name`, `template_code`, `description`, `status`, `create_by`)
VALUES (1, '标准投标文件审批', 'STD_BID_APPROVAL', '标准投标文件审批流程，3级顺序签批', 0, 'admin');

INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (1, '技术审核', 1, 'tech_reviewer', 48);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (1, '部门经理审核', 2, 'dept_manager', 72);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (1, '高层领导审批', 3, 'senior_leader', 96);

-- 快速通道审批（2节点）
INSERT INTO `bid_approval_flow_template` (`id`, `template_name`, `template_code`, `description`, `status`, `create_by`)
VALUES (2, '快速通道审批', 'FAST_APPROVAL', '快速审批流程，2级签批', 0, 'admin');

INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (2, '部门经理审核', 1, 'dept_manager', 24);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (2, '高层领导审批', 2, 'senior_leader', 48);

-- 高层重点项目审批（4节点）
INSERT INTO `bid_approval_flow_template` (`id`, `template_name`, `template_code`, `description`, `status`, `create_by`)
VALUES (3, '高层重点项目审批', 'VIP_APPROVAL', '重点项目审批流程，4级签批', 0, 'admin');

INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (3, '技术负责人审核', 1, 'tech_leader', 24);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (3, '专业审核', 2, 'professional_reviewer', 48);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (3, '部门经理审核', 3, 'dept_manager', 72);
INSERT INTO `bid_approval_node_template` (`template_id`, `node_name`, `node_order`, `approver_role`, `timeout_hours`)
VALUES (3, '高层领导审批', 4, 'senior_leader', 96);
```

### 菜单初始数据

```sql
-- 一级菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `visible`, `perms`, `icon`)
VALUES ('协同与审批', 0, 2, '/collaboration', NULL, 'M', '0', '', 'editor');

-- 二级菜单（假设一级菜单ID为上述插入的ID）
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `visible`, `perms`, `icon`)
VALUES ('协同编辑', {一级菜单ID}, 1, 'edit', 'collaboration/edit/index', 'C', '0', 'collaboration:edit:list', '');

INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `visible`, `perms`, `icon`)
VALUES ('版本管理', {一级菜单ID}, 2, 'version', 'collaboration/version/index', 'C', '0', 'collaboration:version:list', '');

INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `visible`, `perms`, `icon`)
VALUES ('审批流程', {一级菜单ID}, 3, 'approval', 'collaboration/approval/index', 'C', '0', 'collaboration:approval:list', '');
```
