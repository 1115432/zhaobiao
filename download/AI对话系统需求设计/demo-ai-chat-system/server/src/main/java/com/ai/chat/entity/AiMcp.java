package com.ai.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI MCP配置实体
 * 
 * 对应ai_mcp表，记录MCP服务器配置信息。
 * 支持两种连接方式：stdio(标准输入输出)和sse(Server-Sent Events)。
 * stdio方式使用command字段指定启动命令，sse方式使用sseUrl字段指定连接地址。
 * enabled控制是否启用，online记录当前在线状态（需重新加载检测）。
 */
@Data
@TableName("ai_mcp")
public class AiMcp {

    /** MCP配置ID，VARCHAR(32)雪花主键 */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 服务器名称 */
    private String mcpName;

    /** 连接方式(stdio/sse) */
    private String connType;

    /** 启动命令(stdio方式) */
    private String command;

    /** SSE地址(sse方式) */
    private String sseUrl;

    /** 环境变量JSON */
    private String envVars;

    /** 描述 */
    private String description;

    /** 启用状态 0禁用 1启用 */
    private Integer enabled;

    /** 在线状态 0离线 1在线 */
    private Integer online;

    /** 创建人 */
    private String createBy;

    /** 更新人 */
    private String updateBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 0正常 1删除 */
    @TableLogic
    private Integer isDeleted;
}
