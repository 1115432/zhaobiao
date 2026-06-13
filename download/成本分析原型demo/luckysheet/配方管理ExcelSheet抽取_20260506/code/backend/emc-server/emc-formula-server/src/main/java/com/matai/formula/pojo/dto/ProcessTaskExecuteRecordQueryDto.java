package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import com.matai.formula.pojo.bo.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工序任务执行记录查询DTO
 *
 * @author System
 * @date 2025/1/20
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工序任务执行记录查询参数")
public class ProcessTaskExecuteRecordQueryDto extends BaseQuery {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单类型")
    private ProcessTaskOrderType orderType;

    @Schema(description = "工序类型")
    private ProcessTaskTypeEnum taskType;

    @Schema(description = "执行人ID")
    private Long executorId;

    @Schema(description = "执行人姓名")
    private String executorName;

    @Schema(description = "工作台ID")
    private Long workstationId;

    @Schema(description = "状态")
    private ProcessTaskStatusEnum status;

    @Schema(description = "开始时间-起始")
    private LocalDateTime startTimeBegin;

    @Schema(description = "开始时间-结束")
    private LocalDateTime startTimeEnd;

    @Schema(description = "结束时间-起始")
    private LocalDateTime endTimeBegin;

    @Schema(description = "结束时间-结束")
    private LocalDateTime endTimeEnd;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "产品名称")
    private String productName;
}