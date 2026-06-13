package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 项目表单提交评审数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目表单提交评审数据传输对象")
public class ProjectFormSubmitReviewDto {

    @NotNull(message = "表单实例ID不能为空")
    @Schema(description = "表单实例ID")
    private Long projectFormId;
}
