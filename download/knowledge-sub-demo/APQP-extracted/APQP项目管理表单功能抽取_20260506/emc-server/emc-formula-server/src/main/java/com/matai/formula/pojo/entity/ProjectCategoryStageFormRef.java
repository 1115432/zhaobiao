package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 项目分类阶段表单模板关联实体
 * 对应表：apqp_project_category_stage_form_ref
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_category_stage_form_ref")
@Accessors(chain = true)
public class ProjectCategoryStageFormRef extends BaseEntity {

    /**
     * 阶段配置ID（逻辑关联 apqp_project_category_stage_config.id）
     */
    @TableField("stage_config_id")
    private Long stageConfigId;

    /**
     * 表单模板ID（逻辑关联 apqp_form_tpl.id）
     */
    @TableField("form_tpl_id")
    private Long formTplId;

    /**
     * 表单排序（阶段内排序，数值越小越靠前）
     */
    @TableField("form_order")
    private Integer formOrder;

    /**
     * 跨阶段连续序号（项目分类维度从1开始）
     */
    @TableField("sequence_number")
    private Integer sequenceNumber;
}
