package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 原料基础信息实体类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_material")
public class Material extends BaseEntity {

    @TableField("material_name")
    private String materialName;

    @TableField("material_code")
    private String materialCode;

    @TableField("material_type")
    private Integer materialType;

    @TableField("cost")
    private BigDecimal cost;

    @TableField("bh")
    private Integer bh;

    @TableField("category_id")
    private Long categoryId;

    @TableField("supplier")
    private String supplier;

    @TableField("remark")
    private String remark;

    @TableField("status")
    private Integer status;

    @TableField("json")
    private String json;
}
