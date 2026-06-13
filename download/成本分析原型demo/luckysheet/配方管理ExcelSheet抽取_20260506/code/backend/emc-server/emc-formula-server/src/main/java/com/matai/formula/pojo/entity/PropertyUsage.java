package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.PropertyUseType;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 属性使用记录关联表实体类
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_property_usage")
public class PropertyUsage extends BaseEntity {

    /**
     * 属性ID，关联property表
     */
    @TableField("property_id")
    private Long propertyId;

    /**
     * 数据ID，关联具体业务数据
     */
    @TableField("data_id")
    private Long dataId;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @TableField("use_type")
    private PropertyUseType useType;

    /**
     * 是否必填：0-否，1-是
     */
    @TableField("is_require")
    private Integer isRequire;
}