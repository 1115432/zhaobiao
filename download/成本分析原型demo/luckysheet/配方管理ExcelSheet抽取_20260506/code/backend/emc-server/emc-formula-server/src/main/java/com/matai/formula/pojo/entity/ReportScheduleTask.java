package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告定时任务实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_schedule_task")
public class ReportScheduleTask extends BaseEntity {

    /**
     * 任务名称
     */
    @TableField("task_name")
    private String taskName;

    /**
     * 关联模板ID
     */
    @TableField("template_id")
    private Long templateId;

    /**
     * 模板名称
     */
    @TableField("template_name")
    private String templateName;

    /**
     * 执行频率（每天/每周/每月/触发式）
     */
    @TableField("frequency")
    private String frequency;

    /**
     * 执行时间 HH:mm
     */
    @TableField("execute_time")
    private String executeTime;

    /**
     * 输出格式
     */
    @TableField("output_format")
    private String outputFormat;

    /**
     * 自动发送邮件：0-否 1-是
     */
    @TableField("auto_email")
    private Integer autoEmail;

    /**
     * 收件人（多邮箱以分号分隔）
     */
    @TableField("recipients")
    private String recipients;

    /**
     * 任务描述
     */
    @TableField("description")
    private String description;

    /**
     * 状态：0-禁用 1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 下次执行时间
     */
    @TableField("next_execute_time")
    private LocalDateTime nextExecuteTime;

    /**
     * 上次执行时间
     */
    @TableField("last_execute_time")
    private LocalDateTime lastExecuteTime;

    /**
     * 上次结果：1-成功 2-失败
     */
    @TableField("last_result")
    private Integer lastResult;
}
