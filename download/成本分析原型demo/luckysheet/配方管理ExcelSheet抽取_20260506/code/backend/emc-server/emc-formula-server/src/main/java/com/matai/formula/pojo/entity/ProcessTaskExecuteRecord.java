package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工序任务执行记录
 *
 * @author System
 * @date 2025/1/20
 * @description 记录工序任务的执行过程，包括开始时间、结束时间、Q-Time等信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_task_execute_record")
@Accessors(chain = true)
public class ProcessTaskExecuteRecord extends BaseEntity {

    /**
     * 关联的工序任务ID
     */
    private Long processTaskId;

    /**
     * 归属配方单或中间体单ID
     */
    private Long orderId;

    /**
     * 订单类型：配方单/中间体单
     */
    private ProcessTaskOrderType orderType;

    /**
     * 工序类型
     */
    private ProcessTaskTypeEnum taskType;

    /**
     * 工序类型中文名称
     */
    private String taskTypeName;

    /**
     * 执行人ID
     */
    private Long executorId;

    /**
     * 执行人姓名
     */
    private String executorName;

    /**
     * 工作台ID
     */
    private Long workstationId;

    /**
     * 工作台名称
     */
    private String workstationName;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * Q-Time（分钟）
     */
    private Integer qTime;

    /**
     * 状态
     */
    private ProcessTaskStatusEnum status;

    /**
     * 执行时长（分钟）
     */
    private Integer durationMinutes;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 执行数据（JSON格式）
     */
    @TableField("`execute_data`")
    private String executeData;

    /**
     * 备注
     */
    private String remark;
}