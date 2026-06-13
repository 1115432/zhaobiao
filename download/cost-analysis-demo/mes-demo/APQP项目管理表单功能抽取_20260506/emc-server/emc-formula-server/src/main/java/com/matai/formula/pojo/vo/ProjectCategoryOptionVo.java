package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 项目分类可选项视图对象（用于下拉选择）
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@Schema(description = "项目分类可选项视图对象")
public class ProjectCategoryOptionVo {

    @Schema(description = "项目分类ID")
    private Long id;

    @Schema(description = "项目分类名称")
    private String categoryName;
}
