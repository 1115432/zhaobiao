package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 产品分类编辑数据传输对象
 *
 * @author Matai
 * @date 2025-12-30
 */
@Data
@Schema(description = "产品分类编辑数据传输对象")
public class ProductCategoryUpdateDto {

    @NotNull(message = "产品分类ID不能为空")
    @Schema(description = "产品分类ID")
    private Long id;

    @NotBlank(message = "产品分类名称不能为空")
    @Size(max = 30, message = "产品分类名称最大长度为30字符")
    @Schema(description = "产品分类名称")
    private String categoryName;

    @Schema(description = "项目分类ID列表")
    private List<Long> projectCategoryIds;
}
