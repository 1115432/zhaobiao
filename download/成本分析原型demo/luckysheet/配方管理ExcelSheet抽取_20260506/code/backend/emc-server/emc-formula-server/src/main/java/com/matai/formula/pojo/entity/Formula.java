package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配方基础信息实体类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_formula")
public class Formula extends BaseEntity {

    @TableField("formula_name")
    private String formulaName;

    @TableField("formula_code")
    private String formulaCode;

    @TableField("formula_model_id")
    private Long formulaModelId;

    @TableField("formula_version")
    private String formulaVersion;

    @TableField("base_formula_id")
    private Long baseFormulaId;

    @TableField("status")
    private Integer status;

    @TableField("json")
    private String json;
}
