package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 报告定时任务数据传输对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告定时任务数据传输对象")
public class ReportScheduleTaskDto {

    @NotBlank(message = "任务名称不能为空")
    @Size(max = 200, message = "任务名称最大长度为200字符")
    @Schema(description = "任务名称")
    private String taskName;

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "关联模板ID")
    private Long templateId;

    @NotBlank(message = "执行频率不能为空")
    @Size(max = 20, message = "执行频率最大长度为20字符")
    @Schema(description = "执行频率（每天/每周/每月/触发式）")
    private String frequency;

    @NotBlank(message = "执行时间不能为空")
    @Size(max = 10, message = "执行时间最大长度为10字符")
    @Schema(description = "执行时间 HH:mm")
    private String executeTime;

    @Size(max = 20, message = "输出格式最大长度为20字符")
    @Schema(description = "输出格式")
    private String outputFormat;

    @Schema(description = "自动发送邮件：0-否 1-是")
    private Integer autoEmail;

    @Size(max = 1000, message = "收件人最大长度为1000字符")
    @Schema(description = "收件人（多邮箱以分号分隔）")
    private String recipients;

    @Schema(description = "任务描述")
    private String description;
}
