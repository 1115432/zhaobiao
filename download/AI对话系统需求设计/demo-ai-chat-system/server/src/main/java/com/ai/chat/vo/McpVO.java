package com.ai.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * MCP配置响应VO
 * 
 * 返回给前端的MCP服务器配置信息视图对象。
 * 包含服务器基本信息、连接方式、启用/在线状态等。
 */
@Data
public class McpVO {

    /** MCP配置ID */
    private String id;

    /** 服务器名称 */
    private String mcpName;

    /** 连接方式(stdio/sse) */
    private String connType;

    /** 启动命令 */
    private String command;

    /** SSE地址 */
    private String sseUrl;

    /** 环境变量JSON */
    private String envVars;

    /** 描述 */
    private String description;

    /** 启用状态 0禁用 1启用 */
    private Integer enabled;

    /** 在线状态 0离线 1在线 */
    private Integer online;

    /** 创建时间 */
    private LocalDateTime createTime;
}
