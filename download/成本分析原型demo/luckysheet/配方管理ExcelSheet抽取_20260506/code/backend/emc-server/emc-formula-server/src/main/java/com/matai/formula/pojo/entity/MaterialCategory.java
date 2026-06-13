package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 原料分类实体类
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_material_category")
public class MaterialCategory extends BaseEntity {

    @TableField("`category_name`")
    private String categoryName;

    @TableField("`code`")
    private String code;

    @TableField("`enable_granularity_data`")
    private Integer enableGranularityData;

    @TableField("`system`")
    private Boolean system;

}
