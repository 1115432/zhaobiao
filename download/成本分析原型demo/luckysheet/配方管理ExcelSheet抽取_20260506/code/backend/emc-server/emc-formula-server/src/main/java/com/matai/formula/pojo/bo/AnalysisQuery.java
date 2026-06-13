package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 数据分析查询参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "数据分析查询对象")
@Accessors(chain = true)
public class AnalysisQuery {

    @Schema(description = "时间范围：TODAY/WEEK/MONTH")
    private String timeRange;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "工序类型")
    private Integer taskType;

    @Schema(description = "工位ID")
    private Long workstationId;

    @Schema(description = "统计维度：DAY/WEEK/MONTH/TASK_TYPE/WORKSTATION")
    private String dimension;

    @Schema(description = "设备类型")
    private Integer equipmentType;

    @Schema(description = "检测类型")
    private String testType;
}
