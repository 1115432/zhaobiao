package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 产品分类实体类
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_product_category")
public class ProductCategory extends BaseEntity {

    @TableField("category_name")
    private String categoryName;
}
