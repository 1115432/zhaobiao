package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目分类数据传输对象
 * 用于接收前端提交的项目分类创建/编辑请求
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "项目分类数据传输对象")
public class ProjectCategoryDTO {

    @Schema(description = "项目分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "项目分类名称不能为空")
    @Size(max = 30, message = "项目分类名称不能超过30字符")
    private String categoryName;

    @Schema(description = "关联产品分类ID")
    private Long productCategoryId;
}
