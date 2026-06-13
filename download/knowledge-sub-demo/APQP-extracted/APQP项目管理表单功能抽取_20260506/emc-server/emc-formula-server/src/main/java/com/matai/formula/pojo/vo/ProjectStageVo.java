package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目阶段实例视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目阶段实例视图对象")
public class ProjectStageVo {

    @Schema(description = "阶段实例ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "阶段模板ID")
    private Long stageTplId;

    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "阶段排序")
    private Integer stageOrder;

    @Schema(description = "阶段状态（未开始/进行中/已完成）")
    private String status;

    @Schema(description = "计划结束日期")
    private LocalDate planEndDate;

    @Schema(description = "实际结束日期")
    private LocalDate actualEndDate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
