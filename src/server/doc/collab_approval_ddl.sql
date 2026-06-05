-- ============================================================
-- 协同与审批模块 DDL
-- 创建日期：2026-06-04
-- 说明：包含协同编辑、版本管理、审批流程三大子模块的9张业务表
-- ============================================================

-- 1. 协同文档表
-- 存储协同文档元数据，doc_name对应Yjs room名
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
-- 存储Yjs文档的二进制快照数据，用于版本管理和断线重连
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
-- 存储文档评论/批注数据，支持嵌套回复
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
-- 存储协同编辑中的任务分配数据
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
-- 存储文档版本历史，支持版本标签、差异对比、版本回滚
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
-- 定义审批流程模板，一个模板包含多个审批节点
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
-- 定义审批流程的各审批节点，按node_order顺序执行
CREATE TABLE `bid_approval_node_template` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_id`     bigint       NOT NULL                COMMENT '关联模板ID',
  `node_order`      int          NOT NULL                COMMENT '节点顺序（从1开始）',
  `node_name`       varchar(100) NOT NULL                COMMENT '节点名称',
  `approver_type`   varchar(20)  NOT NULL                COMMENT '审批人类型：user指定用户/role指定角色/dept_head部门负责人',
  `approver_id`     bigint       DEFAULT NULL            COMMENT '审批人ID（用户ID/角色ID/部门ID）',
  `timeout_hours`   int          DEFAULT NULL            COMMENT '超时时间（小时），null不限',
  `create_time`     datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点模板表';

-- 8. 审批流程实例表
-- 存储每次发起的审批流程实例，关联模板和文档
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
-- 存储每个审批节点的审批动作记录，实现审批意见留痕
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
