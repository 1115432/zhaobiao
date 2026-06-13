package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 中间体分类实体类
 *
 * @author Matai
 * @date 2025-09-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_intermediate_category")
public class IntermediateCategory extends BaseEntity {

    @TableField("category_name")
    private String categoryName;
}