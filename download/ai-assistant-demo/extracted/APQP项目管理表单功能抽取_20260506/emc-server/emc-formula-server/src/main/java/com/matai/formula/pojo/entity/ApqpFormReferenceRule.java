package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP 表单引用规则主表（关系存储，物化至 apqp_form_tpl_meta.reference_rules_json）
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "apqp_form_reference_rule", autoResultMap = true)
public class ApqpFormReferenceRule extends BaseEntity {

    @TableField("form_tpl_id")
    private Long formTplId;

    @TableField("rule_id")
    private String ruleId;

    @TableField("rule_type")
    private String ruleType;

    @TableField("enabled")
    private Integer enabled;

    @TableField("priority")
    private Integer priority;

    @TableField("fill_mode")
    private String fillMode;

    @TableField("merge_policy")
    private String mergePolicy;

    @TableField("merge_options_json")
    private String mergeOptionsJson;

    @TableField("shared_value_key")
    private String sharedValueKey;

    @TableField("source_revision_policy")
    private String sourceRevisionPolicy;

    @TableField("cardinality")
    private String cardinality;

    @TableField("sync_mode")
    private String syncMode;

    @TableField("description")
    private String description;

    @TableField("target_form_tpl_id")
    private Long targetFormTplId;

    @TableField("target_page_key")
    private String targetPageKey;

    @TableField("target_path")
    private String targetPath;

    @TableField("target_kind")
    private String targetKind;

    @TableField("revision")
    private Integer revision;
}
