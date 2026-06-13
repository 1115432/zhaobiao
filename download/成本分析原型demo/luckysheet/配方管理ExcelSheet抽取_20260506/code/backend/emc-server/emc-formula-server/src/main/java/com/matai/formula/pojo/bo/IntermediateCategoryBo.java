package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.pojo.entity.IntermediateCategory;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 中间体分类BO
 *
 * @author Matai
 * @date 2025-09-02
 */
@AutoMapper(target = IntermediateCategory.class)
@Data
@Schema(description = "中间体分类请求对象")
public class IntermediateCategoryBo {

    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称不能超过100个字符")
    private String categoryName;
}