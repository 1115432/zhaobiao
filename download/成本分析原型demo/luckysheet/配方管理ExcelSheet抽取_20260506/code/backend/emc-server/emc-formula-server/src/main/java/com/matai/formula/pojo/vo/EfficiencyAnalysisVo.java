package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 工序执行效率分析视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工序执行效率分析视图对象")
public class EfficiencyAnalysisVo {

    @Schema(description = "各工序类型效率数据")
    private List<Map<String, Object>> efficiencyData;

    @Schema(description = "完成率")
    private BigDecimal completionRate;

    @Schema(description = "取消率")
    private BigDecimal cancelRate;

    @Schema(description = "Q-Time超时率")
    private BigDecimal qTimeOverdueRate;
}
