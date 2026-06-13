package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 中间体详情页 — 历史下单记录列表项
 */
@Data
@Schema(description = "中间体历史下单记录")
public class IntermediateOrderHistoryVo {

    @Schema(description = "下达记录ID")
    private Long id;

    @Schema(description = "生产批号")
    private String batchNo;

    @Schema(description = "下单时间 yyyy-MM-dd HH:mm:ss")
    private String orderTime;

    @Schema(description = "生产重量(kg)")
    private BigDecimal productionWeight;

    @Schema(description = "下单人姓名")
    private String ordererName;

    @Schema(description = "订单状态码（与 FormulaOrderStatusEnum 一致）")
    private Integer orderStatus;

    @Schema(description = "未生产前是否允许撤回或修改")
    private Boolean canWithdrawOrModify;
}
