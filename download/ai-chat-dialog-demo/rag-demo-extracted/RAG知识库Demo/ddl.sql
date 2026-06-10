-- =====================================================
-- RAG 知识库功能 DDL
-- 数据库：singulo-dev（MySQL 8.0+）
-- =====================================================

-- 1. RAG 知识库主表
CREATE TABLE `rag_knowledge_base` (
  `id`                bigint NOT NULL COMMENT '主键ID-雪花算法',
  `name`              varchar(64) NOT NULL COMMENT '知识库名称',
  `description`       varchar(500) DEFAULT NULL COMMENT '知识库描述',
  `icon`              varchar(8) DEFAULT '?' COMMENT '图标emoji',
  `icon_color`        varchar(16) DEFAULT 'blue' COMMENT '图标颜色(blue/green/purple/orange/pink/teal)',
  `file_count`        int DEFAULT '0' COMMENT '文件数量',
  `total_size`        bigint DEFAULT '0' COMMENT '总容量(字节)',
  `vector_count`      int DEFAULT '0' COMMENT '向量片段数量',
  `is_global`         tinyint(1) DEFAULT '0' COMMENT '是否全局知识库(0否1是)',
  `attr`              varchar(16) DEFAULT 'personal' COMMENT '属性: global/project/personal',
  `is_valid`          tinyint(1) DEFAULT '1' COMMENT '逻辑删除(0删除1有效)',
  `create_user`       bigint NOT NULL COMMENT '创建人ID',
  `create_time`       datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`       bigint DEFAULT NULL COMMENT '更新人ID',
  `update_time`       datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`         bigint NOT NULL COMMENT '租户ID',
  `collection_name`   varchar(128) DEFAULT NULL COMMENT 'Milvus Collection名称',
  `embedding_dimension` int DEFAULT '1024' COMMENT '向量维度',
  `index_type`        varchar(32) DEFAULT 'IVF_FLAT' COMMENT '索引类型',
  `metric_type`       varchar(32) DEFAULT 'COSINE' COMMENT '度量类型',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_user` (`tenant_id`, `create_user`, `is_valid`),
  KEY `idx_global` (`is_global`, `is_valid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库主表';

-- 2. RAG 知识库文件表
CREATE TABLE `rag_knowledge_file` (
  `id`            bigint NOT NULL COMMENT '主键ID-雪花算法',
  `kb_id`         bigint NOT NULL COMMENT '关联知识库ID',
  `file_name`     varchar(255) NOT NULL COMMENT '文件名',
  `file_type`     varchar(16) NOT NULL COMMENT '文件类型(MD/PDF/DOCX/XLSX/PPTX/TXT/HTML/JSON/YAML/XML/CSV)',
  `file_size`     bigint NOT NULL COMMENT '文件大小(字节)',
  `minio_path`    varchar(500) NOT NULL COMMENT 'MinIO存储路径',
  `parse_status`  tinyint(1) DEFAULT '1' COMMENT '解析状态(1解析中 2解析完成 3解析失败)',
  `parse_error`   varchar(500) DEFAULT NULL COMMENT '解析失败原因',
  `vector_count`  int DEFAULT '0' COMMENT '向量片段数量',
  `vector_status` tinyint(1) DEFAULT '1' COMMENT '向量状态(1处理中 2已完成 3失败)',
  `vector_error`  varchar(500) DEFAULT NULL COMMENT '向量生成失败原因',
  `chunks`        text COMMENT '文本片段JSON存储',
  `is_valid`      tinyint(1) DEFAULT '1' COMMENT '逻辑删除(0删除1有效)',
  `create_user`   bigint NOT NULL COMMENT '创建人ID',
  `create_time`   datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`   bigint DEFAULT NULL COMMENT '更新人ID',
  `update_time`   datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`     bigint NOT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_kb_id` (`kb_id`, `is_valid`),
  KEY `idx_tenant` (`tenant_id`, `is_valid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG知识库文件表';

-- 3. RAG 容量配置表
CREATE TABLE `rag_capacity` (
  `id`             bigint NOT NULL COMMENT '主键ID-雪花算法',
  `owner_type`     varchar(8) NOT NULL COMMENT '所有者类型: tenant-租户, user-用户',
  `owner_id`       bigint NOT NULL COMMENT '所有者ID',
  `total_capacity` bigint DEFAULT '104857600' COMMENT '总容量(字节,默认100MB)',
  `used_capacity`  bigint DEFAULT '0' COMMENT '已用容量(字节)',
  `is_valid`       tinyint(1) DEFAULT '1' COMMENT '逻辑删除(0删除1有效)',
  `create_user`    bigint NOT NULL COMMENT '创建人ID',
  `create_time`    datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`    bigint DEFAULT NULL COMMENT '更新人ID',
  `update_time`    datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`      bigint NOT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_owner` (`owner_type`, `owner_id`, `is_valid`),
  KEY `idx_tenant` (`tenant_id`, `is_valid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG容量配置表（租户和用户共用）';

-- 4. RAG 向量任务表
CREATE TABLE `rag_vector_task` (
  `id`            bigint NOT NULL COMMENT '主键',
  `kb_id`         bigint NOT NULL COMMENT '知识库ID',
  `file_id`       bigint NOT NULL COMMENT '文件ID',
  `task_type`     tinyint NOT NULL COMMENT '任务类型:1-解析并向量化,2-重新解析',
  `status`        tinyint NOT NULL DEFAULT '1' COMMENT '状态:1-待处理,2-处理中,3-完成,4-失败',
  `retry_count`   int DEFAULT '0' COMMENT '重试次数',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '错误信息',
  `result_data`   text COMMENT '结果数据(JSON)',
  `is_valid`      tinyint(1) DEFAULT '1' COMMENT '逻辑删除(0删除1有效)',
  `create_user`   bigint NOT NULL COMMENT '创建人ID',
  `create_time`   datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user`   bigint DEFAULT NULL COMMENT '更新人ID',
  `update_time`   datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`     bigint NOT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_kb_file` (`kb_id`, `file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG向量任务表';

-- 5. 项目-知识库挂载关系表
-- 注意：生产库表名为 project_knowledge_base_mount
CREATE TABLE `project_knowledge_base_mount` (
  `id`          bigint NOT NULL COMMENT '主键ID-雪花算法',
  `project_id`  bigint NOT NULL COMMENT '项目ID',
  `kb_id`       bigint NOT NULL COMMENT '知识库ID',
  `is_valid`    tinyint(1) DEFAULT '1' COMMENT '逻辑删除(0删除1有效)',
  `create_user` bigint NOT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人ID',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `tenant_id`   bigint NOT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`, `is_valid`),
  KEY `idx_kb` (`kb_id`, `is_valid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目-知识库挂载关系表';
