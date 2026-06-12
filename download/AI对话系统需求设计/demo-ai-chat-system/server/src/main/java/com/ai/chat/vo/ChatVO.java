package com.ai.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对话响应VO
 * 
 * 返回给前端的对话信息视图对象。
 * 包含对话基本信息，不含审计字段和逻辑删除标记。
 */
@Data
public class ChatVO {

    /** 对话ID */
    private String id;

    /** 对话名称 */
    private String chatName;

    /** 当前模型标识 */
    private String modelKey;

    /** 创建时间 */
    private LocalDateTime createTime;
}
