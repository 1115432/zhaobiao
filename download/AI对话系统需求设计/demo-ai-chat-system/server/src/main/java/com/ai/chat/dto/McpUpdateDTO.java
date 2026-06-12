package com.ai.chat.dto;

import lombok.Data;

/**
 * MCP更新请求DTO
 * 
 * 编辑已有MCP服务器配置时的请求参数。
 * 通过id指定要更新的MCP配置，其余字段为新的配置值。
 */
@Data
public class McpUpdateDTO {

    /** MCP配置ID（必填） */
    private String id;

    /** 服务器名称 */
    private String mcpName;

    /** 连接方式：stdio/sse */
    private String connType;

    /** 启动命令 */
    private String command;

    /** SSE地址 */
    private String sseUrl;

    /** 环境变量JSON */
    private String envVars;

    /** 描述 */
    private String description;
}
