package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 引用规则审计
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@TableName(value = "apqp_form_reference_rule_audit", autoResultMap = true)
public class ApqpFormReferenceRuleAudit {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("form_tpl_id")
    private Long formTplId;

    @TableField("action")
    private String action;

    @TableField("rule_id")
    private String ruleId;

    @TableField("before_json")
    private String beforeJson;

    @TableField("after_json")
    private String afterJson;

    @TableField("operator_id")
    private Long operatorId;
}
