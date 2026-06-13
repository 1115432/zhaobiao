package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 产品分类-项目分类关联实体类
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_product_category_project_category_ref")
public class ProductCategoryProjectCategoryRef extends BaseEntity {

    @TableField("product_category_id")
    private Long productCategoryId;

    @TableField("project_category_id")
    private Long projectCategoryId;
}
