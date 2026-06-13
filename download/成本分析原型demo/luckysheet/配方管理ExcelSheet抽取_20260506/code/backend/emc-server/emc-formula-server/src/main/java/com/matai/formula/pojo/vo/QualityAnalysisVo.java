package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 质量检测分析视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "质量检测分析视图对象")
public class QualityAnalysisVo {

    @Schema(description = "总体合格率")
    private BigDecimal overallPassRate;

    @Schema(description = "各检测项目通过率")
    private List<Map<String, Object>> itemPassRates;

    @Schema(description = "合格率趋势")
    private List<Map<String, Object>> passRateTrend;

    @Schema(description = "检测记录列表")
    private List<Map<String, Object>> list;
}
