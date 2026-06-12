package com.ai.chat.dto;

import lombok.Data;

/**
 * MCP查询请求DTO
 * 
 * 分页查询MCP配置列表时的请求参数。
 * 支持按搜索关键词过滤服务器名称。
 */
@Data
public class McpQueryDTO {

    /** 当前页码（从1开始） */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 搜索关键词（按服务器名称模糊查询，可选） */
    private String keyword;
}
