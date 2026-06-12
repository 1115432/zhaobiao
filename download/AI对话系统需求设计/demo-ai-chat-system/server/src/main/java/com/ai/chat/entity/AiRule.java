package com.ai.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI规则实体
 * 
 * 对应ai_rule表，记录约束AI行为的规则定义。
 * 规则按优先级从高到低应用：high>medium>low。
 * priorityOrder用于同优先级内的排序，支持上移/下移操作。
 * enabled控制是否启用，禁用后该规则不再约束AI行为。
 */
@Data
@TableName("ai_rule")
public class AiRule {

    /** 规则ID，VARCHAR(32)雪花主键 */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 规则名称 */
    private String ruleName;

    /** 规则内容 */
    private String ruleContent;

    /** 优先级(high/medium/low) */
    private String priority;

    /** 优先级排序序号（数值越小优先级越高） */
    private Integer priorityOrder;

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
