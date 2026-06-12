package com.ai.chat.dto;

import lombok.Data;

/**
 * 消息查询请求DTO
 * 
 * 分页查询对话消息时的请求参数。
 * 按chatId查询指定对话的消息列表，按创建时间正序排列。
 */
@Data
public class MessageQueryDTO {

    /** 对话ID（必填） */
    private String chatId;

    /** 当前页码（从1开始） */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 20;
}
