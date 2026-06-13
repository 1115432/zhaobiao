package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.PropertyType;
import com.matai.formula.enums.PropertyUseType;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 属性实体类
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_property")
public class Property extends BaseEntity {

    /**
     * 属性名称
     */
    @TableField("property_name")
    private String propertyName;

    /**
     * 属性类型：1-数值，2-单行文本
     */
    @TableField("property_type")
    private PropertyType propertyType;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @TableField("use_type")
    private PropertyUseType useType;

    /**
     * 单位
     */
    @TableField("unit")
    private String unit;
}