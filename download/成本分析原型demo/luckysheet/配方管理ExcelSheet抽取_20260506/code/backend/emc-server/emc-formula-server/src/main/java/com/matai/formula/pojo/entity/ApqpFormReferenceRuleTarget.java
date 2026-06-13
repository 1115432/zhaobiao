package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * SHARED_SOURCE 目标行
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@TableName("apqp_form_reference_rule_target")
public class ApqpFormReferenceRuleTarget {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("rule_pk")
    private Long rulePk;

    @TableField("ordinal")
    private Integer ordinal;

    @TableField("form_tpl_id")
    private Long formTplId;

    @TableField("page_key")
    private String pageKey;

    @TableField("path")
    private String path;

    @TableField("kind")
    private String kind;

    @TableField("deleted")
    private Integer deleted;
}
