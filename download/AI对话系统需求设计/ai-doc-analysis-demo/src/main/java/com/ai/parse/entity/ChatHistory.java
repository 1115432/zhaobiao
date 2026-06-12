package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 对话历史实体类
 * 对应数据库表 chat_history
 * 存储用户与AI的对话消息记录
 */
@Data
public class ChatHistory {

    /** 记录ID，自增主键 */
    private Long id;

    /** 会话ID，逻辑关联同一会话的多条消息 */
    private String sessionId;

    /** 角色（user/assistant/system） */
    private String role;

    /** 消息内容 */
    private String content;

    /** 消息时间 */
    private LocalDateTime createdAt;
}
