package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工况简报实体
 * 注意：数据库表无create_by、update_by、update_time列，需排除BaseEntity对应字段
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_work_condition_report")
public class WorkConditionReport extends BaseEntity {

    /** 表中无create_by字段，排除BaseEntity自动映射 */
    @TableField(exist = false)
    private Long createBy;

    /** 表中无update_by字段，排除BaseEntity自动映射 */
    @TableField(exist = false)
    private Long updateBy;

    /** 表中无update_time字段，排除BaseEntity自动映射 */
    @TableField(exist = false)
    private LocalDateTime updateTime;

    /** 简报编码 */
    private String reportCode;

    /** 统计开始时间 */
    private LocalDateTime statStartTime;

    /** 统计结束时间 */
    private LocalDateTime statEndTime;

    /** 生产任务概况（JSON） */
    private String taskSummary;

    /** 工位运行概况（JSON） */
    private String workstationSummary;

    /** 设备状态概况（JSON） */
    private String equipmentSummary;

    /** 工序执行概况（JSON） */
    private String processSummary;

    /** 检测任务概况（JSON） */
    private String testSummary;

    /** 生成人ID */
    private Long generateBy;

    /** 生成时间 */
    private LocalDateTime generateTime;
}
