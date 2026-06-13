package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工序任务执行记录VO
 *
 * @author System
 * @date 2025/1/20
 * @description
 */
@Data
@Schema(description = "工序任务执行记录")
public class ProcessTaskExecuteRecordVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "关联的工序任务ID")
    private Long processTaskId;

    @Schema(description = "归属配方单或中间体单ID")
    private Long orderId;

    @Schema(description = "订单类型")
    private ProcessTaskOrderType orderType;

    @Schema(description = "订单类型中文")
    private String orderTypeName;

    @Schema(description = "工序类型")
    private ProcessTaskTypeEnum taskType;

    @Schema(description = "工序类型中文名称")
    private String taskTypeName;

    @Schema(description = "执行人ID")
    private Long executorId;

    @Schema(description = "执行人姓名")
    private String executorName;

    @Schema(description = "工作台ID")
    private Long workstationId;

    @Schema(description = "工作台名称")
    private String workstationName;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "Q-Time（分钟）")
    private Integer qTime;

    @Schema(description = "状态")
    private ProcessTaskStatusEnum status;

    @Schema(description = "状态中文")
    private String statusName;

    @Schema(description = "执行时长（分钟）")
    private Integer durationMinutes;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "执行数据（JSON格式）")
    private String executeData;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}