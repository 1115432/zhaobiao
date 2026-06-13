package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 表单批注保存数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "表单批注保存数据传输对象")
public class FormAnnotationSaveDto {

    @Schema(description = "批注ID（新增时为空，编辑时必填）")
    private Long id;

    @NotNull(message = "表单模板ID不能为空")
    @Schema(description = "表单模板ID")
    private Long formTplId;

    @Size(max = 200, message = "锚点Key最大长度为200字符")
    @Schema(description = "锚点Key（字段/区域定位）")
    private String anchorKey;

    @NotBlank(message = "批注内容不能为空")
    @Schema(description = "批注内容")
    private String content;

    @Schema(description = "排序（数值越小越靠前）")
    private Integer sortOrder;
}
