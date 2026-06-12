package com.ai.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI消息实体
 * 
 * 对应ai_message表，记录对话中的每条消息。
 * 支持四种角色：user(用户)、assistant(AI回复)、system(系统)、tool(MCP工具)。
 * AI回复时记录使用的模型标识，工具调用时记录工具名称和调用ID。
 * 子表不设逻辑删除，通过对话的逻辑删除级联控制。
 */
@Data
@TableName("ai_message")
public class AiMessage {

    /** 消息ID，VARCHAR(32)雪花主键 */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 所属对话ID */
    private String chatId;

    /** 角色(user/assistant/system/tool) */
    private String role;

    /** 消息内容 */
    private String content;

    /** 使用的模型标识(AI回复时记录) */
    private String modelKey;

    /** MCP工具名称(tool角色时记录) */
    private String toolName;

    /** 工具调用ID(tool角色时记录) */
    private String toolCallId;

    /** 工具调用列表(assistant角色时记录,JSON格式) */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String toolCalls;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
