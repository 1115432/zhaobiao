package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目切换产品分类数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目切换产品分类数据传输对象")
public class ProjectSwitchCategoryDto {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目ID")
    private Long projectId;

    @NotNull(message = "新产品分类ID不能为空")
    @Schema(description = "新产品分类ID")
    private Long newProductCategoryId;

    @NotBlank(message = "切换原因不能为空")
    @Size(max = 500, message = "切换原因最大长度为500字符")
    @Schema(description = "切换原因")
    private String switchReason;
}
