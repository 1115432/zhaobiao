package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 历史任务导出VO
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@Schema(description = "历史任务导出VO")
public class HistoryTaskExportVo {

    @Schema(description = "排产日期")
    private String scheduleDate;

    @Schema(description = "完成时间")
    private String completeTime;

    @Schema(description = "产线/设备")
    private String productionLine;

    @Schema(description = "任务类型")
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

    @Schema(description = "执行人")
    private String executorName;

    @Schema(description = "状态")
    private String statusName;
}
