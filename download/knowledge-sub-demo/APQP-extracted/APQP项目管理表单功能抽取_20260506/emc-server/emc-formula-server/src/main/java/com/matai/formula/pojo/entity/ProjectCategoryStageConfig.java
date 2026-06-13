package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 项目分类阶段配置实体
 * 对应表：apqp_project_category_stage_config
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_category_stage_config")
@Accessors(chain = true)
public class ProjectCategoryStageConfig extends BaseEntity {

    /**
     * 项目分类ID（逻辑关联 apqp_project_category.id）
     */
    @TableField("project_category_id")
    private Long projectCategoryId;

    /**
     * 阶段名称
     */
    @TableField("stage_name")
    private String stageName;

    /**
     * 阶段排序（数值越小越靠前）
     */
    @TableField("stage_order")
    private Integer stageOrder;
}
