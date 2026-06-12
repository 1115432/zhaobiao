-- AI对话系统 - 数据库建表脚本

-- AI对话表
CREATE TABLE IF NOT EXISTS `ai_chat` (
  `id`           VARCHAR(32)  NOT NULL COMMENT '对话ID',
  `chat_name`    VARCHAR(128) NOT NULL COMMENT '对话名称',
  `model_key`    VARCHAR(32)  NOT NULL COMMENT '当前模型标识(deepseek/glm/kimi)',
  `create_by`    VARCHAR(32)  NOT NULL COMMENT '创建人',
  `update_by`    VARCHAR(32)  NULL     COMMENT '更新人',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`   TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  INDEX `idx_create_by` (`create_by`),
  INDEX `idx_model_key` (`model_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI对话表';

-- AI消息表
CREATE TABLE IF NOT EXISTS `ai_message` (
  `id`           VARCHAR(32)  NOT NULL COMMENT '消息ID',
  `chat_id`      VARCHAR(32)  NOT NULL COMMENT '所属对话ID',
  `role`         VARCHAR(32)  NOT NULL COMMENT '角色(user/assistant/system/tool)',
  `content`      TEXT         NOT NULL COMMENT '消息内容',
  `model_key`    VARCHAR(32)  NULL     COMMENT '使用的模型标识(AI回复时记录)',
  `tool_name`    VARCHAR(128) NULL     COMMENT 'MCP工具名称(tool角色时记录)',
  `tool_call_id` VARCHAR(64)  NULL     COMMENT '工具调用ID(tool角色时记录)',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_chat_id` (`chat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI消息表';

-- AI MCP配置表
CREATE TABLE IF NOT EXISTS `ai_mcp` (
  `id`           VARCHAR(32)  NOT NULL COMMENT 'MCP配置ID',
  `mcp_name`     VARCHAR(128) NOT NULL COMMENT '服务器名称',
  `conn_type`    VARCHAR(32)  NOT NULL COMMENT '连接方式(stdio/sse)',
  `command`      VARCHAR(512) NULL     COMMENT '启动命令(stdio方式)',
  `sse_url`      VARCHAR(512) NULL     COMMENT 'SSE地址(sse方式)',
  `env_vars`     TEXT         NULL     COMMENT '环境变量JSON',
  `description`  VARCHAR(512) NULL     COMMENT '描述',
  `enabled`      TINYINT      NOT NULL DEFAULT 1 COMMENT '启用状态 0禁用 1启用',
  `online`       TINYINT      NOT NULL DEFAULT 0 COMMENT '在线状态 0离线 1在线',
  `create_by`    VARCHAR(32)  NOT NULL COMMENT '创建人',
  `update_by`    VARCHAR(32)  NULL     COMMENT '更新人',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`   TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI MCP配置表';

-- AI技能表
CREATE TABLE IF NOT EXISTS `ai_skill` (
  `id`            VARCHAR(32)  NOT NULL COMMENT '技能ID',
  `skill_name`    VARCHAR(128) NOT NULL COMMENT '技能名称',
  `description`   VARCHAR(512) NULL     COMMENT '描述',
  `mcp_id`        VARCHAR(32)  NULL     COMMENT '关联MCP服务器ID',
  `skill_content` TEXT         NULL     COMMENT '技能内容定义',
  `enabled`       TINYINT      NOT NULL DEFAULT 1 COMMENT '启用状态 0禁用 1启用',
  `create_by`     VARCHAR(32)  NOT NULL COMMENT '创建人',
  `update_by`     VARCHAR(32)  NULL     COMMENT '更新人',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  INDEX `idx_mcp_id` (`mcp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI技能表';

-- AI规则表
CREATE TABLE IF NOT EXISTS `ai_rule` (
  `id`             VARCHAR(32)  NOT NULL COMMENT '规则ID',
  `rule_name`      VARCHAR(128) NOT NULL COMMENT '规则名称',
  `rule_content`   TEXT         NOT NULL COMMENT '规则内容',
  `priority`       VARCHAR(32)  NOT NULL COMMENT '优先级(high/medium/low)',
  `priority_order` INT          NOT NULL COMMENT '优先级排序序号',
  `enabled`        TINYINT      NOT NULL DEFAULT 1 COMMENT '启用状态 0禁用 1启用',
  `create_by`      VARCHAR(32)  NOT NULL COMMENT '创建人',
  `update_by`      VARCHAR(32)  NULL     COMMENT '更新人',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  INDEX `idx_priority_order` (`priority_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI规则表';
