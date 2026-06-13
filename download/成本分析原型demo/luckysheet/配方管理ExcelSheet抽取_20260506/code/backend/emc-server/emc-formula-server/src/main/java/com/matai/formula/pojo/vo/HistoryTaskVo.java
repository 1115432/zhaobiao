package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 历史任务列表VO
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@Schema(description = "历史任务列表VO")
public class HistoryTaskVo {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "排产日期")
    private String scheduleDate;

    @Schema(description = "完成时间")
    private String completeTime;

    @Schema(description = "产线/设备")
    private String productionLine;

    @Schema(description = "任务类型（1配方单，2中间体单）")
    private Integer taskType;

    @Schema(description = "任务类型名称")
    private String taskTypeName;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "产品代码")
    private String productCode;

    @Schema(description = "批号")
    private String batchNo;

    @Schema(description = "计划数量")
    private String planQuantity;

    @Schema(description = "实际数量")
    private String actualQuantity;

    @Schema(description = "执行人ID")
    private Long executorId;

    @Schema(description = "执行人姓名")
    private String executorName;

    @Schema(description = "状态（4已完成，7已归档）")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "订单类型（1配方单，2中间体单）")
    private Integer orderType;
}
