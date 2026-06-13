package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP阶段主数据实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_stage_tpl")
public class StageTpl extends BaseEntity {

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

    /**
     * 阶段描述
     */
    @TableField("description")
    private String description;

    /**
     * 启用状态（1-启用，0-停用）
     */
    @TableField("enabled")
    private Integer enabled;
}
