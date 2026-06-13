package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工序单打印记录视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工序单打印记录视图对象")
public class ProcessOrderPrintLogVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "工序单ID")
    private Long processOrderId;

    @Schema(description = "工序单编号")
    private String orderCode;

    @Schema(description = "打印人ID")
    private Long printBy;

    @Schema(description = "打印时间")
    private LocalDateTime printTime;

    @Schema(description = "打印份数")
    private Integer printCopies;

    @Schema(description = "打印状态：1-成功，2-失败")
    private Integer printStatus;

    @Schema(description = "失败原因")
    private String failReason;
}
