package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告定时任务视图对象
 */
@Data
@Schema(description = "报告定时任务视图对象")
public class ReportScheduleTaskVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "关联模板ID")
    private Long templateId;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "执行频率（每天/每周/每月/触发式）")
    private String frequency;

    @Schema(description = "执行时间 HH:mm")
    private String executeTime;

    @Schema(description = "输出格式")
    private String outputFormat;

    @Schema(description = "自动发送邮件：0-否 1-是")
    private Integer autoEmail;

    @Schema(description = "收件人（多邮箱以分号分隔）")
    private String recipients;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;

    @Schema(description = "下次执行时间")
    private LocalDateTime nextExecuteTime;

    @Schema(description = "上次执行时间")
    private LocalDateTime lastExecuteTime;

    @Schema(description = "上次结果：1-成功 2-失败")
    private Integer lastResult;

    @Schema(description = "创建人姓名")
    private String createUserName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
