package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.FormulaOrderStatusEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 中间体下达表
 *
 * @author HuYiBao
 * @data 2025/9/10 15:58
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_intermediate_order")
public class IntermediateOrder extends BaseEntity {

    @TableField("material_id")
    private Long materialId;

    /**
     * 是否试验料：0-批量，1-试验料
     */
    @TableField("is_test_material")
    private Boolean isTestMaterial;

    @TableField("json")
    private String json;

    /**
     * 状态
     */
    private FormulaOrderStatusEnum status;
}
