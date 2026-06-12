package com.ai.chat.dto;

import lombok.Data;

/**
 * Rule查询请求DTO
 * 
 * 分页查询规则列表时的请求参数。
 * 支持按搜索关键词过滤规则名称。
 */
@Data
public class RuleQueryDTO {

    /** 当前页码（从1开始） */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 搜索关键词（按规则名称模糊查询，可选） */
    private String keyword;
}
