-- ============================================================
-- RAG知识库模块 DDL
-- 数据库：ry-vue
-- 执行时间：2026-06-08
-- 说明：RAG知识库模块五张新增表建表脚本
-- 约束：无外键约束，子表通过索引逻辑关联主表
-- ============================================================

USE `ry-vue`;

-- 1. RAG知识库主表
CREATE TABLE IF NOT EXISTS `rag_knowledge_base` (
  `id`                  bigint       NOT NULL                COMMENT '主键-雪花算法',
  `name`                varchar(100) NOT NULL                COMMENT '知识库名称',
  `description`         varchar(500) DEFAULT NULL            COMMENT '知识库描述',
  `icon`                varchar(16)  DEFAULT '📚'            COMMENT '图标emoji',
  `icon_color`          varchar(16)  DEFAULT '#8a5fc8'       COMMENT '图标颜色',
  `attr`                varchar(16)  NOT NULL DEFAULT 'personal' COMMENT '属性: global/project/personal',
  `file_count`          int          DEFAULT 0               COMMENT '文件数',
  `total_size`          bigint       DEFAULT 0               COMMENT '总大小(字节)',
  `vector_count`        int          DEFAULT 0               COMMENT '向量总数',
  `mount_count`         int          DEFAULT 0               COMMENT '挂载次数',
  `collection_name`     varchar(128) DEFAULT NULL            COMMENT 'Milvus集合名',
  `embedding_dimension` int          DEFAULT 1024            COMMENT '向量维度',
  `index_type`          varchar(32)  DEFAULT 'IVF_FLAT'      COMMENT '索引类型',
  `metric_type`         varchar(32)  DEFAULT 'COSINE'        COMMENT '距离度量',
  `project_id`          bigint       DEFAULT NULL            COMMENT '项目属性库关联项目ID',
  `create_by`           bigint       NOT NULL                COMMENT '创建人',
  `create_time`         datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`           bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`         datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`            char(1)      DEFAULT '0'             COMMENT '删除标志 0正常 2删除',
  PRIMARY KEY (`id`),
  KEY `idx_attr` (`attr`, `del_flag`),
  KEY `idx_create_by` (`create_by`, `del_flag`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库主表';

-- 2. RAG知识库文件表
CREATE TABLE IF NOT EXISTS `rag_knowledge_file` (
  `id`             bigint       NOT NULL                COMMENT '主键-雪花算法',
  `kb_id`          bigint       NOT NULL                COMMENT '知识库ID',
  `file_name`      varchar(255) NOT NULL                COMMENT '文件名',
  `file_type`      varchar(16)  NOT NULL                COMMENT '文件类型',
  `file_size`      bigint       NOT NULL                COMMENT '文件大小(字节)',
  `minio_path`     varchar(500) NOT NULL                COMMENT 'MinIO存储路径',
  `parse_status`   tinyint      DEFAULT 0               COMMENT '解析状态 0待1中2成功3失败',
  `parse_error`    varchar(500) DEFAULT NULL            COMMENT '解析错误信息',
  `vector_count`   int          DEFAULT 0               COMMENT '向量数',
  `vector_status`  tinyint      DEFAULT 0               COMMENT '向量化状态 0待1中2成功3失败',
  `vector_error`   varchar(500) DEFAULT NULL            COMMENT '向量化错误信息',
  `chunks`         int          DEFAULT 0               COMMENT '分块数',
  `create_by`      bigint       NOT NULL                COMMENT '上传人',
  `create_time`    datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `update_by`      bigint       DEFAULT NULL            COMMENT '更新人',
  `update_time`    datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag`       char(1)      DEFAULT '0'             COMMENT '删除标志 0正常 2删除',
  PRIMARY KEY (`id`),
  KEY `idx_kb_id` (`kb_id`, `del_flag`),
  KEY `idx_parse_status` (`parse_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库文件表';

-- 3. RAG容量配置表
CREATE TABLE IF NOT EXISTS `rag_capacity` (
  `id`             bigint      NOT NULL                COMMENT '主键-雪花算法',
  `owner_type`     varchar(16) NOT NULL                COMMENT '所有者类型 tenant/user',
  `owner_id`       bigint      NOT NULL                COMMENT '所有者ID',
  `total_capacity` bigint      DEFAULT 5368709120      COMMENT '总容量(字节,默认5GB)',
  `used_capacity`  bigint      DEFAULT 0               COMMENT '已用容量(字节)',
  `update_time`    datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_owner` (`owner_type`, `owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG容量配置表';

-- 4. RAG向量化任务表
CREATE TABLE IF NOT EXISTS `rag_vector_task` (
  `id`          bigint       NOT NULL                COMMENT '主键-雪花算法',
  `kb_id`       bigint       NOT NULL                COMMENT '知识库ID',
  `file_id`     bigint       NOT NULL                COMMENT '文件ID',
  `task_type`   varchar(16)  NOT NULL                COMMENT '任务类型 parse/vector/reparse',
  `status`      tinyint      DEFAULT 0               COMMENT '状态 0待1中2成功3失败',
  `error_msg`   varchar(1000) DEFAULT NULL           COMMENT '错误信息',
  `chunk_count` int          DEFAULT 0               COMMENT '分块数量',
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` datetime     DEFAULT NULL            COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG向量化任务表';

-- 5. 项目知识库挂载关系表
CREATE TABLE IF NOT EXISTS `project_knowledge_base_mount` (
  `id`          bigint   NOT NULL                COMMENT '主键-雪花算法',
  `project_id`  bigint   NOT NULL                COMMENT '投标项目ID',
  `kb_id`       bigint   NOT NULL                COMMENT '知识库ID',
  `mount_user`  bigint   NOT NULL                COMMENT '挂载操作人',
  `mount_time`  datetime DEFAULT CURRENT_TIMESTAMP COMMENT '挂载时间',
  `del_flag`    char(1)  DEFAULT '0'             COMMENT '删除标志 0正常 2删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_kb` (`project_id`, `kb_id`, `del_flag`),
  KEY `idx_kb_id` (`kb_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目知识库挂载关系表';
