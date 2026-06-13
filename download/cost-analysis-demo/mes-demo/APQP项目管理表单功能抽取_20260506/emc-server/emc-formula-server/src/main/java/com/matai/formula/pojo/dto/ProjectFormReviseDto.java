package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目表单发起修订数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目表单发起修订数据传输对象")
public class ProjectFormReviseDto {

    @NotNull(message = "表单实例ID不能为空")
    @Schema(description = "表单实例ID")
    private Long projectFormId;

    @NotBlank(message = "修订原因不能为空")
    @Size(max = 500, message = "修订原因最大长度为500字符")
    @Schema(description = "修订原因")
    private String reviseReason;
}
