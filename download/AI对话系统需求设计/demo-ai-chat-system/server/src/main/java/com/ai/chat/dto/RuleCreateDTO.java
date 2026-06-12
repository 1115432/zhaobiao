package com.ai.chat.dto;

import lombok.Data;

/**
 * Rule新增请求DTO
 * 
 * 新增规则时的请求参数。
 * priority为high/medium/low，priorityOrder由后端自动计算。
 */
@Data
public class RuleCreateDTO {

    /** 规则名称（必填） */
    private String ruleName;

    /** 规则内容（必填） */
    private String ruleContent;

    /** 优先级：high/medium/low（必填） */
    private String priority;
}
