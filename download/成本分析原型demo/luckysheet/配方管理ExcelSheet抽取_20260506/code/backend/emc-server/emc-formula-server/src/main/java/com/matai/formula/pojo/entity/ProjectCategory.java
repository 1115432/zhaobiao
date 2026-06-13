package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目分类实体类（固定可选项主数据）
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_category")
public class ProjectCategory extends BaseEntity {

    /**
     * 项目分类名称
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 关联产品分类ID
     */
    @TableField(exist = false)
    private Long productCategoryId;

    /**
     * 启用状态（1-启用，0-停用）
     */
    @TableField("enabled")
    private Integer enabled;
}
