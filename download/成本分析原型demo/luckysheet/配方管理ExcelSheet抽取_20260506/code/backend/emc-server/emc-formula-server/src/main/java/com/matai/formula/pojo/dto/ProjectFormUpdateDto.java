package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 任务更新DTO
 *
 * @author AI
 * @date 2026-01-27
 */
@Data
@Schema(description = "任务更新DTO")
public class ProjectFormUpdateDto {

    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "责任部门ID")
    private Long departmentId;

    @Size(max = 30, message = "责任部门名称长度不能超过30个字符")
    @Schema(description = "责任部门名称")
    private String departmentName;

    @Schema(description = "责任人ID")
    private Long ownerId;

    @Size(max = 30, message = "责任人姓名长度不能超过30个字符")
    @Schema(description = "责任人姓名")
    private String ownerName;

    @Schema(description = "审核人ID")
    private Long reviewerId;

    @Size(max = 30, message = "审核人姓名长度不能超过30个字符")
    @Schema(description = "审核人姓名")
    private String reviewerName;

    @Schema(description = "计划完成时间")
    private LocalDate planCompleteDate;
}
