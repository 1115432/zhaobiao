package com.ai.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 技能响应VO
 * 
 * 返回给前端的技能信息视图对象。
 * 包含技能基本信息、关联MCP名称、启用状态等。
 */
@Data
public class SkillVO {

    /** 技能ID */
    private String id;

    /** 技能名称 */
    private String skillName;

    /** 描述 */
    private String description;

    /** 关联MCP服务器ID */
    private String mcpId;

    /** 关联MCP服务器名称（冗余字段，便于前端直接展示） */
    private String mcpName;

    /** 技能内容定义 */
    private String skillContent;

    /** 启用状态 0禁用 1启用 */
    private Integer enabled;

    /** 创建时间 */
    private LocalDateTime createTime;
}
