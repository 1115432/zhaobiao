package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 配方型号实体类
 *
 * @author Matai
 * @date 2025-11-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_formula_model")
public class FormulaModel extends BaseEntity {

    @TableField("model_code")
    private String modelCode;

    @TableField("model_name")
    private String modelName;
}

