package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP表单批注/注意事项实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_form_annotation")
public class FormAnnotation extends BaseEntity {

    /**
     * 表单模板ID（逻辑关联 apqp_form_tpl.id）
     */
    @TableField("form_tpl_id")
    private Long formTplId;

    /**
     * 锚点Key（字段/区域定位）
     */
    @TableField("anchor_key")
    private String anchorKey;

    /**
     * 批注内容
     */
    @TableField("content")
    private String content;

    /**
     * 排序（数值越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;
}
