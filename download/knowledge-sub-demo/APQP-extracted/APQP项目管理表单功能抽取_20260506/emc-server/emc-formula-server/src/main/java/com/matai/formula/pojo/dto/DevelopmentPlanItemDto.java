package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 开发计划项DTO
 *
 * @author AI
 * @date 2026-01-23
 */
@Data
@Schema(description = "开发计划项DTO")
public class DevelopmentPlanItemDto {

    @NotNull(message = "表单实例ID不能为空")
    @Schema(description = "表单实例ID")
    private Long formId;

    @Schema(description = "责任部门ID")
    private Long departmentId;

    @Size(max = 100, message = "责任部门名称最大长度为100字符")
    @Schema(description = "责任部门名称")
    private String departmentName;

    @Schema(description = "责任人ID")
    private Long ownerId;

    @Size(max = 50, message = "责任人姓名最大长度为50字符")
    @Schema(description = "责任人姓名")
    private String ownerName;

    @Schema(description = "审核人ID")
    private Long reviewerId;

    @Size(max = 100, message = "审核人姓名最大长度为100字符")
    @Schema(description = "审核人姓名")
    private String reviewerName;

    @Schema(description = "计划完成时间")
    private LocalDate planCompleteDate;
}
