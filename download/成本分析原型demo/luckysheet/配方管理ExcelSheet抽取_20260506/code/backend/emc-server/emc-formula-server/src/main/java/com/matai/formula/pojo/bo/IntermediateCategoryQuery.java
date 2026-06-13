package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询中间体分类BO
 *
 * @author Matai
 * @date 2025-09-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询中间体分类请求对象")
public class IntermediateCategoryQuery extends BaseQuery {

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    private String categoryName;
}