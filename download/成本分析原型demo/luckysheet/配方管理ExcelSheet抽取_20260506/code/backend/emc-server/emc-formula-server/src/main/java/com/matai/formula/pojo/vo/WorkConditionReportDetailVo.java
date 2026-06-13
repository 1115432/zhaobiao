package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 工况简报详情视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工况简报详情视图对象")
public class WorkConditionReportDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "简报编码")
    private String reportCode;

    @Schema(description = "统计开始时间")
    private LocalDateTime statStartTime;

    @Schema(description = "统计结束时间")
    private LocalDateTime statEndTime;

    @Schema(description = "生产任务概况")
    private Map<String, Object> taskSummary;

    @Schema(description = "工位运行概况")
    private Map<String, Object> workstationSummary;

    @Schema(description = "设备状态概况")
    private Map<String, Object> equipmentSummary;

    @Schema(description = "工序执行概况")
    private Map<String, Object> processSummary;

    @Schema(description = "检测任务概况")
    private Map<String, Object> testSummary;

    @Schema(description = "生成人ID")
    private Long generateBy;

    @Schema(description = "生成时间")
    private LocalDateTime generateTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "生成人姓名")
    private String creator;
}
