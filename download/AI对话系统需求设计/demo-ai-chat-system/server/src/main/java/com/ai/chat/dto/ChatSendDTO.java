package com.ai.chat.dto;

import lombok.Data;

/**
 * 发送消息请求DTO
 * 
 * 用户在对话中发送消息时的请求参数。
 * chatId指定目标对话，content为用户输入的消息内容。
 */
@Data
public class ChatSendDTO {

    /** 目标对话ID */
    private String chatId;

    /** 用户消息内容 */
    private String content;
}
