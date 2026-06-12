package com.ai.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息响应VO
 * 
 * 返回给前端的消息信息视图对象。
 * 包含消息角色、内容、模型标签、工具调用信息等。
 */
@Data
public class MessageVO {

    /** 消息ID */
    private String id;

    /** 所属对话ID */
    private String chatId;

    /** 角色(user/assistant/system/tool) */
    private String role;

    /** 消息内容 */
    private String content;

    /** 使用的模型标识 */
    private String modelKey;

    /** MCP工具名称 */
    private String toolName;

    /** 工具调用ID */
    private String toolCallId;

    /** 工具调用列表(assistant角色时记录,JSON格式) */
    private String toolCalls;

    /** 创建时间 */
    private LocalDateTime createTime;
}
