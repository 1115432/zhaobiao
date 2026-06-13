package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务执行日志视图对象
 */
@Data
@Schema(description = "定时任务执行日志视图对象")
public class ReportScheduleLogVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联任务ID")
    private Long taskId;

    @Schema(description = "触发时间")
    private LocalDateTime triggerTime;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "执行结果：1-成功 2-失败")
    private Integer result;

    @Schema(description = "执行消息/错误信息")
    private String message;

    @Schema(description = "生成的报告实例ID")
    private Long reportInstanceId;
}
