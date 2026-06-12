package com.ai.chat.dto;

import lombok.Data;

/**
 * Skill新增请求DTO
 * 
 * 新增技能时的请求参数。
 * mcpId可选，为空表示独立定义的技能。
 */
@Data
public class SkillCreateDTO {

    /** 技能名称（必填） */
    private String skillName;

    /** 描述（可选） */
    private String description;

    /** 关联MCP服务器ID（可选，为空表示独立定义） */
    private String mcpId;

    /** 技能内容定义（可选） */
    private String skillContent;
}
