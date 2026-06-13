package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工艺参数参考：某产线下可供选择的订单批号
 *
 * @author GPT
 */
@Data
@Schema(description = "产线下历史订单批号（参考批号下拉）")
public class FormulaOrderBatchRefVo {

    @Schema(description = "订单批号（配方单批号）")
    private String batchNo;

    @Schema(description = "下单时间")
    private LocalDateTime createTime;
}
