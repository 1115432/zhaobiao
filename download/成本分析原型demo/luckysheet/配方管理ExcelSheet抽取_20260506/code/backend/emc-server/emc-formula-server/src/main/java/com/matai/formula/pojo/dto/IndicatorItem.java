package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 检测指标项
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "检测指标项")
public class IndicatorItem {

    @Schema(description = "指标名称")
    private String indicatorName;

    @Schema(description = "指标编码")
    private String indicatorCode;

    @Schema(description = "检测值")
    private BigDecimal value;

    @Schema(description = "标准下限")
    private BigDecimal lowerLimit;

    @Schema(description = "标准上限")
    private BigDecimal upperLimit;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "是否合格: pass/fail/pending")
    private String result;
}
