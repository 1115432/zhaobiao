package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工况简报列表视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工况简报列表视图对象")
public class WorkConditionReportVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "简报编码")
    private String reportCode;

    @Schema(description = "统计开始时间")
    private LocalDateTime statStartTime;

    @Schema(description = "统计结束时间")
    private LocalDateTime statEndTime;

    @Schema(description = "生成人ID")
    private Long generateBy;

    @Schema(description = "生成时间")
    private LocalDateTime generateTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "任务总数")
    private Integer taskTotal;

    @Schema(description = "完成率")
    private Double completionRate;

    @Schema(description = "设备可用率")
    private Double deviceAvailRate;

    @Schema(description = "检测合格率")
    private Double testPassRate;

    @Schema(description = "生成人姓名")
    private String creator;
}
