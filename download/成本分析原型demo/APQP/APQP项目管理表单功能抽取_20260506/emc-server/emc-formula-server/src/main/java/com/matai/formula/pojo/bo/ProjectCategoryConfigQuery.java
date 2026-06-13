package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 项目分类查询对象
 * 用于封装项目分类列表查询条件
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "项目分类查询对象")
@Accessors(chain = true)
public class ProjectCategoryConfigQuery extends BaseQuery {

    @Schema(description = "项目分类名称，支持模糊查询")
    private String categoryName;

    @Schema(description = "启用状态，精确匹配")
    private Boolean enabled;

    @Schema(description = "关联产品分类ID，精确匹配")
    private Long productCategoryId;
}
