package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 产品分类列表视图对象
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@Schema(description = "产品分类列表视图对象")
public class ProductCategoryListVo {

    @Schema(description = "产品分类ID")
    private Long id;

    @Schema(description = "产品分类名称")
    private String categoryName;

    @Schema(description = "项目分类ID列表")
    private List<Long> projectCategoryIds;

    @Schema(description = "项目分类名称列表")
    private List<String> projectCategoryNames;

    @Schema(description = "是否可删除（true-可删除，false-不可删除）")
    private Integer canDelete;

    @JsonIgnore
    @Schema(hidden = true)
    private String projectCategoryIdsStr;

    @JsonIgnore
    @Schema(hidden = true)
    private String projectCategoryNamesStr;
}
