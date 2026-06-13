package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 产品分类查询对象
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "产品分类查询对象")
public class ProductCategoryQuery extends BaseQuery {

    @Schema(description = "产品分类名称（可选，用于筛选）")
    private String categoryName;
}
