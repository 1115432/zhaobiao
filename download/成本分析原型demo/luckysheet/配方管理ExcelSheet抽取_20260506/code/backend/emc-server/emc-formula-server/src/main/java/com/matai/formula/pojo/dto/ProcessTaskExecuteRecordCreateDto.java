package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工序任务执行记录创建DTO
 *
 * @author System
 * @date 2025/1/20
 * @description
 */
@Data
@Schema(description = "工序任务执行记录创建参数")
public class ProcessTaskExecuteRecordCreateDto {

    @Schema(description = "关联的工序任务ID", required = true)
    @NotNull(message = "工序任务ID不能为空")
    private Long processTaskId;

    @Schema(description = "归属配方单或中间体单ID", required = true)
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "订单类型", required = true)
    @NotNull(message = "订单类型不能为空")
    private ProcessTaskOrderType orderType;

    @Schema(description = "工序类型", required = true)
    @NotNull(message = "工序类型不能为空")
    private ProcessTaskTypeEnum taskType;

    @Schema(description = "工序类型中文名称")
    private String taskTypeName;

    @Schema(description = "执行人ID", required = true)
    @NotNull(message = "执行人ID不能为空")
    private Long executorId;

    @Schema(description = "执行人姓名")
    private String executorName;

    @Schema(description = "工作台ID")
    private Long workstationId;

    @Schema(description = "工作台名称")
    private String workstationName;

    @Schema(description = "开始时间", required = true)
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "Q-Time（分钟）")
    private Integer qTime;

    @Schema(description = "状态", required = true)
    @NotNull(message = "状态不能为空")
    private ProcessTaskStatusEnum status;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "执行数据（JSON格式）")
    private String executeData;

    @Schema(description = "备注")
    private String remark;
}