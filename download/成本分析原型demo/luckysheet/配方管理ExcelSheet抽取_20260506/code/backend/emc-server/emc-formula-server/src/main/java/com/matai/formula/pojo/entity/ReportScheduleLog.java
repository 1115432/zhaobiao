package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 定时任务执行日志实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_schedule_log")
public class ReportScheduleLog extends BaseEntity {

    /**
     * 关联任务ID
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 触发时间
     */
    @TableField("trigger_time")
    private LocalDateTime triggerTime;

    /**
     * 完成时间
     */
    @TableField("complete_time")
    private LocalDateTime completeTime;

    /**
     * 执行结果：1-成功 2-失败
     */
    @TableField("result")
    private Integer result;

    /**
     * 执行消息/错误信息
     */
    @TableField("message")
    private String message;

    /**
     * 生成的报告实例ID
     */
    @TableField("report_instance_id")
    private Long reportInstanceId;
}
