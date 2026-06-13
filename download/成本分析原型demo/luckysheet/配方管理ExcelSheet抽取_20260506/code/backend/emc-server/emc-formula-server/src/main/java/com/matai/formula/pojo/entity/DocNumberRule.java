package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP受控编号规则实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_doc_number_rule")
public class DocNumberRule extends BaseEntity {

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;

    /**
     * 规则表达式
     */
    @TableField("rule_expr")
    private String ruleExpr;

    /**
     * 启用状态（1-启用，0-停用）
     */
    @TableField("enabled")
    private Integer enabled;
}
