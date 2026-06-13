package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 表单模板预览元数据实体类
 *
 * @author AI
 * @date 2026-01-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "apqp_form_tpl_meta", autoResultMap = true)
public class FormTplMeta extends BaseEntity {

    /**
     * 表单模板ID
     */
    @TableField("form_tpl_id")
    private Long formTplId;

    /**
     * 表单名称
     */
    @TableField("form_name")
    private String formName;

    /**
     * 文件编号
     */
    @TableField("file_code")
    private String fileCode;

    /**
     * 模板版本
     */
    @TableField("tpl_version")
    private String tplVersion;

    /**
     * 页面标识
     */
    @TableField("page_key")
    private String pageKey;

    /**
     * 预览元数据JSON
     */
    @TableField(value = "meta_json")
    private String metaJson;

    @TableField("reference_rules_json")
    private String referenceRulesJson;

    /**
     * 保存年限
     */
    @TableField("retention_years")
    private Integer retentionYears;

    /**
     * 页脚备注
     */
    @TableField("footer_remark")
    private String footerRemark;
}
