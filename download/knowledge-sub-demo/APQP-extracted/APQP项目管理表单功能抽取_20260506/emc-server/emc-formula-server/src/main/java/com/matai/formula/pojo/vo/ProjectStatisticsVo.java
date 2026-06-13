package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 项目统计信息视图对象
 *
 * @author AI
 * @date 2026-01-27
 */
@Data
@Schema(description = "项目统计信息视图对象")
public class ProjectStatisticsVo {

    @Schema(description = "当前阶段名称")
    private String currentStageName;

    @Schema(description = "当前阶段截止日期")
    private LocalDate currentStageDeadline;

    @Schema(description = "已完成任务数")
    private Integer completedCount;

    @Schema(description = "总任务数")
    private Integer totalCount;

    @Schema(description = "延期任务数")
    private Integer delayedCount;
}
