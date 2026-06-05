-- ============================================================
-- 协同编辑模块 DDL — MySQL 持久化方案
-- 用于 Hocuspocus / y-websocket 的数据库扩展
-- ============================================================

-- -----------------------------------------------------------
-- 1. 协同文档表：存储文档元数据
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collab_document` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        VARCHAR(128)  NOT NULL                COMMENT '文档唯一标识（对应Yjs room名）',
  `doc_title`       VARCHAR(255)  DEFAULT NULL            COMMENT '文档显示标题',
  `doc_type`        VARCHAR(32)   DEFAULT 'docx'          COMMENT '文档类型：docx/xlsx/pdf',
  `project_id`      BIGINT        DEFAULT NULL            COMMENT '关联项目ID',
  `created_by`      VARCHAR(64)   DEFAULT NULL            COMMENT '创建人',
  `created_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by`      VARCHAR(64)   DEFAULT NULL            COMMENT '最后修改人',
  `updated_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `del_flag`        CHAR(1)       DEFAULT '0'             COMMENT '删除标志（0=存在 2=删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_name` (`doc_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同文档表';

-- -----------------------------------------------------------
-- 2. 文档快照表：存储 Yjs 文档的二进制更新数据
--    Hocuspocus Database Extension 可直接对接此表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collab_document_snapshot` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        VARCHAR(128)  NOT NULL                COMMENT '文档唯一标识',
  `snapshot_data`   LONGBLOB      NOT NULL                COMMENT 'Yjs 文档快照（二进制）',
  `version`         INT           DEFAULT 1               COMMENT '快照版本号',
  `created_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '快照时间',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_doc_version` (`doc_name`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档快照表';

-- -----------------------------------------------------------
-- 3. 文档更新日志表：存储增量更新（Yjs Update）
--    用于断线重连后的增量同步
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collab_document_update` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        VARCHAR(128)  NOT NULL                COMMENT '文档唯一标识',
  `update_data`     BLOB          NOT NULL                COMMENT 'Yjs 增量更新数据（二进制）',
  `client_id`       INT           DEFAULT NULL            COMMENT 'Yjs 客户端ID',
  `created_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_doc_time` (`doc_name`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档增量更新日志表';

-- -----------------------------------------------------------
-- 4. 协同批注表：存储评论/批注数据
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collab_comment` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        VARCHAR(128)  NOT NULL                COMMENT '文档唯一标识',
  `user_name`       VARCHAR(64)   NOT NULL                COMMENT '批注人姓名',
  `content`         TEXT          NOT NULL                COMMENT '批注内容',
  `status`          CHAR(1)       DEFAULT '0'             COMMENT '状态：0=待解决 1=已解决',
  `anchor_index`    INT           DEFAULT NULL            COMMENT '锚定位置（Quill index）',
  `anchor_length`   INT           DEFAULT NULL            COMMENT '锚定范围长度',
  `parent_id`       BIGINT        DEFAULT NULL            COMMENT '父批注ID（用于回复）',
  `created_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`        CHAR(1)       DEFAULT '0'             COMMENT '删除标志（0=存在 2=删除）',
  PRIMARY KEY (`id`),
  KEY `idx_doc_name` (`doc_name`),
  KEY `idx_user` (`user_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同批注表';

-- -----------------------------------------------------------
-- 5. 在线成员记录表：记录当前在线用户（可由服务端心跳维护）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `collab_online_member` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `doc_name`        VARCHAR(128)  NOT NULL                COMMENT '文档唯一标识',
  `user_name`       VARCHAR(64)   NOT NULL                COMMENT '用户名',
  `user_color`      VARCHAR(16)   DEFAULT NULL            COMMENT '用户颜色（十六进制）',
  `client_id`       INT           DEFAULT NULL            COMMENT 'Yjs 客户端ID',
  `last_heartbeat`  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '最后心跳时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_user` (`doc_name`, `user_name`),
  KEY `idx_heartbeat` (`last_heartbeat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在线成员记录表';
