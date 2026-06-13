package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 原料配比实体类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_material_proportion")
public class MaterialProportion extends BaseEntity {

    @TableField("intermediate_id")
    private Long intermediateId;

    @TableField("material_id")
    private Long materialId;

    @TableField("proportion")
    private BigDecimal proportion;

    @TableField("remark")
    private String remark;
}
