package com.ai.chat.dto;

import lombok.Data;

/**
 * MCP新增请求DTO
 * 
 * 新增MCP服务器配置时的请求参数。
 * connType决定使用command还是sseUrl字段。
 * stdio方式需填写command，sse方式需填写sseUrl。
 */
@Data
public class McpCreateDTO {

    /** 服务器名称（必填） */
    private String mcpName;

    /** 连接方式：stdio/sse（必填） */
    private String connType;

    /** 启动命令（stdio方式必填） */
    private String command;

    /** SSE地址（sse方式必填） */
    private String sseUrl;

    /** 环境变量JSON（可选） */
    private String envVars;

    /** 描述（可选） */
    private String description;
}
