package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 开发计划VO
 *
 * @author AI
 * @date 2026-01-23
 */
@Data
@Schema(description = "开发计划VO")
public class DevelopmentPlanVo {

    @Schema(description = "表单实例ID")
    private Long formId;

    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "阶段排序")
    private Integer stageOrder;

    @Schema(description = "内容序号")
    private Integer contentOrder;

    @Schema(description = "内容名称（表单名称）")
    private String contentName;

    @Schema(description = "责任部门ID")
    private Long departmentId;

    @Schema(description = "责任部门名称")
    private String departmentName;

    @Schema(description = "责任人ID")
    private Long ownerId;

    @Schema(description = "责任人姓名")
    private String ownerName;

    @Schema(description = "审核人ID")
    private Long reviewerId;

    @Schema(description = "审核人姓名")
    private String reviewerName;

    @Schema(description = "计划完成时间")
    private LocalDate planCompleteDate;
}
