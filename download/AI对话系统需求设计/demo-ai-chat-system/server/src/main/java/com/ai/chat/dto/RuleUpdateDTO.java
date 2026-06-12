package com.ai.chat.dto;

import lombok.Data;

/**
 * Rule更新请求DTO
 * 
 * 编辑已有规则时的请求参数。
 * 通过id指定要更新的规则，其余字段为新的配置值。
 */
@Data
public class RuleUpdateDTO {

    /** 规则ID（必填） */
    private String id;

    /** 规则名称 */
    private String ruleName;

    /** 规则内容 */
    private String ruleContent;

    /** 优先级：high/medium/low */
    private String priority;
}
