package com.ai.chat.vo;

import lombok.Data;

/**
 * MCP状态响应VO
 * 
 * 重新加载全部MCP服务器后，返回各服务器的在线状态。
 * 用于前端展示MCP服务器的连通性检测结果。
 */
@Data
public class McpStatusVO {

    /** MCP配置ID */
    private String id;

    /** 服务器名称 */
    private String mcpName;

    /** 在线状态 0离线 1在线 */
    private Integer online;
}
