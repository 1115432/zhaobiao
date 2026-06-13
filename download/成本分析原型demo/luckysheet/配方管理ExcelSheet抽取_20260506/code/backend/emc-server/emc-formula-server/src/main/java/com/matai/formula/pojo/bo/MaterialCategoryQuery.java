package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询原料分类BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询原料分类请求对象")
public class MaterialCategoryQuery extends BaseQuery {

    @Schema(description = "分类名称")
    private String categoryName;
}
