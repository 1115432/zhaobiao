package com.ai.chat.dto;

import lombok.Data;

/**
 * Skill查询请求DTO
 * 
 * 分页查询技能列表时的请求参数。
 * 支持按搜索关键词过滤技能名称。
 */
@Data
public class SkillQueryDTO {

    /** 当前页码（从1开始） */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 搜索关键词（按技能名称模糊查询，可选） */
    private String keyword;
}
