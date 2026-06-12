package com.ai.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI技能实体
 * 
 * 对应ai_skill表，记录AI可调用的技能定义。
 * 技能可关联到指定MCP服务器（通过mcpId），也可独立定义（mcpId为空）。
 * enabled控制是否启用，禁用后AI在对话中不再调用该技能。
 */
@Data
@TableName("ai_skill")
public class AiSkill {

    /** 技能ID，VARCHAR(32)雪花主键 */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 技能名称 */
    private String skillName;

    /** 描述 */
    private String description;

    /** 关联MCP服务器ID（可为空，表示独立定义） */
    private String mcpId;

    /** 技能内容定义 */
    private String skillContent;

    /** 启用状态 0禁用 1启用 */
    private Integer enabled;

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
