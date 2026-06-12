package com.ai.chat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 规则响应VO
 * 
 * 返回给前端的规则信息视图对象。
 * 包含规则名称、内容、优先级、排序序号、启用状态等。
 */
@Data
public class RuleVO {

    /** 规则ID */
    private String id;

    /** 规则名称 */
    private String ruleName;

    /** 规则内容 */
    private String ruleContent;

    /** 优先级(high/medium/low) */
    private String priority;

    /** 优先级排序序号 */
    private Integer priorityOrder;

    /** 启用状态 0禁用 1启用 */
    private Integer enabled;

    /** 创建时间 */
    private LocalDateTime createTime;
}
