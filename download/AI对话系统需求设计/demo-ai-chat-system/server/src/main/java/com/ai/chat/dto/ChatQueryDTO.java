package com.ai.chat.dto;

import lombok.Data;

/**
 * 对话查询请求DTO
 * 
 * 分页查询对话列表时的请求参数。
 * 支持按模型标识筛选对话。
 */
@Data
public class ChatQueryDTO {

    /** 当前页码（从1开始） */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 模型标识筛选（可选） */
    private String modelKey;

    /** 搜索关键词（按对话名称模糊查询，可选） */
    private String keyword;
}
