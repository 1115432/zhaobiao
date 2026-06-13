package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 球磨料关联表实体类
 *
 * @author Matai
 * @date 2025-01-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_ball_mill_material_relation")
public class BallMillMaterialRelation extends BaseEntity {

    /**
     * 球磨料表关联ID
     */
    @TableField("ball_mill_material_id")
    private Long ballMillMaterialId;

    /**
     * 应用配方ID
     */
    @TableField("formula_id")
    private Long formulaId;

    /**
     * 批号
     */
    @TableField("batch_no")
    private String batchNo;
}