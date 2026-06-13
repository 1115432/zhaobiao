package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 中间体历史下达批号（参考批号下拉及回填生产步骤、备注）
 */
@Data
@Schema(description = "中间体历史生产批号及关联文本")
public class IntermediateReferenceBatchVo {

    @Schema(description = "生产批号（中间体订单 batchNo）")
    private String batchNo;

    @Schema(description = "生产步骤")
    private String productionSteps;

    @Schema(description = "备注")
    private String remark;
}
