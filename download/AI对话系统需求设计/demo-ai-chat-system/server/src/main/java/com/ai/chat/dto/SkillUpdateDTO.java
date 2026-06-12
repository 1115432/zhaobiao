package com.ai.chat.dto;

import lombok.Data;

/**
 * Skill更新请求DTO
 * 
 * 编辑已有技能时的请求参数。
 * 通过id指定要更新的技能，其余字段为新的配置值。
 */
@Data
public class SkillUpdateDTO {

    /** 技能ID（必填） */
    private String id;

    /** 技能名称 */
    private String skillName;

    /** 描述 */
    private String description;

    /** 关联MCP服务器ID */
    private String mcpId;

    /** 技能内容定义 */
    private String skillContent;
}
