package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * APQP项目阶段实例实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_stage")
public class ProjectStage extends BaseEntity {

    /**
     * 项目ID（逻辑关联 apqp_project.id）
     */
    @TableField("project_id")
    private Long projectId;

    /**
     * 阶段模板ID（逻辑关联 apqp_stage_tpl.id）
     */
    @TableField("stage_tpl_id")
    private Long stageTplId;

    /**
     * 阶段名称快照
     */
    @TableField("stage_name")
    private String stageName;

    /**
     * 阶段排序快照
     */
    @TableField("stage_order")
    private Integer stageOrder;

    /**
     * 阶段状态（未开始/进行中/已完成）
     */
    @TableField("status")
    private String status;

    /**
     * 计划结束日期
     */
    @TableField("plan_end_date")
    private LocalDate planEndDate;

    /**
     * 实际结束日期
     */
    @TableField("actual_end_date")
    private LocalDate actualEndDate;
}
