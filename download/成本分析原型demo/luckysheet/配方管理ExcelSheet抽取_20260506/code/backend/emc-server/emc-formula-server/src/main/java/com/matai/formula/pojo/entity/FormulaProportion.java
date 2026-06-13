package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 配方配比实体类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_formula_proportion")
public class FormulaProportion extends BaseEntity {

    @TableField("formula_id")
    private Long formulaId;

    @TableField("material_id")
    private Long materialId;

    @TableField("proportion")
    private BigDecimal proportion;

    @TableField("remark")
    private String remark;
}
