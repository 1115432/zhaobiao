package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 任务审核DTO
 *
 * @author AI
 * @date 2026-01-27
 */
@Data
@Schema(description = "任务审核DTO")
public class ProjectFormReviewDto {

    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果(true-通过/false-驳回)")
    private Boolean approved;

    @Size(max = 200, message = "驳回原因长度不能超过200个字符")
    @Schema(description = "驳回原因(驳回时必填)")
    private String rejectReason;
}
