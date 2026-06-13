package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 球磨称重记录实体类
 *
 * @author AI Assistant
 * @date 2025-01-22
 * @description 记录球磨称重工序的详细信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_ball_mill_weighing_record")
public class BallMillWeighingRecord extends BaseEntity {

    /**
     * 工序任务ID
     */
    @TableField("process_task_id")
    private Long processTaskId;

    /**
     * 球磨料编码
     */
    @TableField("ball_mill_material_code")
    private String ballMillMaterialCode;

    /**
     * 配方单ID
     */
    @TableField("formula_order_id")
    private Long formulaOrderId;

    /**
     * 批号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 计划称重重量(kg)
     */
    @TableField("planned_weight")
    private BigDecimal plannedWeight;

    /**
     * 实际称重重量(kg)
     */
    @TableField("actual_weight")
    private BigDecimal actualWeight;

    /**
     * 重量差异(kg) = 实际重量 - 计划重量
     */
    @TableField("weight_difference")
    private BigDecimal weightDifference;

    /**
     * 称重操作员ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 称重操作员姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 称重开始时间
     */
    @TableField("weighing_start_time")
    private LocalDateTime weighingStartTime;

    /**
     * 称重完成时间
     */
    @TableField("weighing_end_time")
    private LocalDateTime weighingEndTime;

    /**
     * 工作台ID
     */
    @TableField("workstation_id")
    private Long workstationId;

    /**
     * 工作台名称
     */
    @TableField("workstation_name")
    private String workstationName;

    /**
     * 称重备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 扩展信息JSON（包含称重设备信息、环境参数等）
     */
    @TableField("json")
    private String json;
}