package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 引用规则来源行
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@TableName(value = "apqp_form_reference_rule_source", autoResultMap = true)
public class ApqpFormReferenceRuleSource {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("rule_pk")
    private Long rulePk;

    @TableField("ordinal")
    private Integer ordinal;

    @TableField("source_type")
    private String sourceType;

    @TableField("form_tpl_id")
    private Long formTplId;

    @TableField("page_key")
    private String pageKey;

    @TableField("path")
    private String path;

    @TableField("scope")
    private String scope;

    @TableField("preset_key")
    private String presetKey;

    @TableField("static_value_json")
    private String staticValueJson;

    @TableField("source_revision_policy")
    private String sourceRevisionPolicy;

    @TableField("deleted")
    private Integer deleted;
}
