package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 球磨料数据检索返回VO
 *
 * @author HuYiBao
 * @date 2025-08-29
 */
@Data
@Schema(description = "球磨料数据检索返回VO")
public class BallMillMaterialSearchVo {

    @Schema(description = "球磨料ID")
    private Long id;

    @Schema(description = "球磨料编码")
    private String ballMillMaterialCode;

    @Schema(description = "应用配方名列表")
    private List<String> formulaNames;

    @Schema(description = "首次生产时间")
    private LocalDateTime firstProductionTime;

    @Schema(description = "累积生产总量(kg)")
    private BigDecimal totalProduction;

    @Schema(description = "批号列表")
    private List<String> batchNos;

    @Schema(description = "原料名列表")
    private List<String> materialNames;

    @Schema(description = "原料信息JSON（用于解析原料名）")
    private String json;
}