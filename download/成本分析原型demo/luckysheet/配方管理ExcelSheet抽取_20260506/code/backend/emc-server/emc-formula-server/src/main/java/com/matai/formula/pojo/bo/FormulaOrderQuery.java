package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询配方检查下单对象
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询配方检查下单请求对象")
public class FormulaOrderQuery extends BaseQuery {

    @Schema(description = "配方ID")
    private Long formulaId;

    @Schema(description = "批号")
    private String batchNo;

    @Schema(description = "最大颗粒度：>75um/75um/55um/45um/35um/20um/12um/<12um")
    private String maxParticleSize;

    @Schema(description = "发单人ID")
    private Long issuerId;

    @Schema(description = "球磨料编码")
    private String ballMillMaterialCode;

    @Schema(description = "球磨单批号")
    private String ballMillBatchNo;

    @Schema(description = "生产产线：63线/75线/92线")
    private String productionLine;

    @Schema(description = "创建者ID", hidden = true)
    private Long createBy;
}