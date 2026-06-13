package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP阶段-表单-分类矩阵实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_stage_form_matrix")
public class StageFormMatrix extends BaseEntity {

    /**
     * 产品分类ID（逻辑关联 apqp_product_category.id）
     */
    @TableField("product_category_id")
    private Long productCategoryId;

    /**
     * 阶段模板ID（逻辑关联 apqp_stage_tpl.id）
     */
    @TableField("stage_tpl_id")
    private Long stageTplId;

    /**
     * 表单模板ID（逻辑关联 apqp_form_tpl.id）
     */
    @TableField("form_tpl_id")
    private Long formTplId;

    /**
     * 是否适用（1-适用，0-不适用）
     */
    @TableField("applicable")
    private Integer applicable;

    /**
     * 是否必填（1-必填，0-非必填）
     */
    @TableField("required")
    private Integer required;

    /**
     * 默认责任角色
     */
    @TableField("default_role")
    private String defaultRole;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
