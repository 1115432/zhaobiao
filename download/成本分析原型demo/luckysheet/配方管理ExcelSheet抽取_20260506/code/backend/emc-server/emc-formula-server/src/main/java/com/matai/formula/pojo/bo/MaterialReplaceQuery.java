package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 原料替代查询对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "原料替代查询对象")
public class MaterialReplaceQuery extends BaseQuery {

    /**
     * 原料名称（模糊查询，匹配原料名称或替换原料名称）
     */
    @Schema(description = "原料名称（模糊查询，匹配原料名称或替换原料名称）")
    private String materialName;
}