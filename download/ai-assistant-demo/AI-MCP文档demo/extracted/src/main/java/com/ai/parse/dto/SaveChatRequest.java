package com.ai.parse.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 保存对话记录请求DTO
 * 将对话历史写入数据库
 */
@Data
public class SaveChatRequest {

    /** 会话ID（可选，不传则自动生成） */
    private String sessionId;

    /** 对话消息列表 */
    private List<MessageItem> messages;

    /**
     * 单条消息
     */
    @Data
    public static class MessageItem {

        /** 角色（user/assistant/system） */
        private String role;

        /** 消息内容 */
        private String content;
    }
}
