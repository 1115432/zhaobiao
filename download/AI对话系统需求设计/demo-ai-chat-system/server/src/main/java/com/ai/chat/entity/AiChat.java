package com.ai.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话实体
 * 
 * 对应ai_chat表，记录对话基本信息。
 * 每个对话拥有唯一ID、名称、当前使用的模型标识。
 * 支持逻辑删除，删除后is_deleted=1。
 */
@Data
@TableName("ai_chat")
public class AiChat {

    /** 对话ID，VARCHAR(32)雪花主键 */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 对话名称 */
    private String chatName;

    /** 当前模型标识(deepseek/glm/kimi) */
    private String modelKey;

    /** 创建人 */
    private String createBy;

    /** 更新人 */
    private String updateBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 0正常 1删除 */
    @TableLogic
    private Integer isDeleted;
}
