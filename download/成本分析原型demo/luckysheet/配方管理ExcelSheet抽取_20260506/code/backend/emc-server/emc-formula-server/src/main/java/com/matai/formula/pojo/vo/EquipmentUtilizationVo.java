package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 设备利用率分析视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "设备利用率分析视图对象")
public class EquipmentUtilizationVo {

    @Schema(description = "在线率")
    private BigDecimal onlineRate;

    @Schema(description = "故障率")
    private BigDecimal faultRate;

    @Schema(description = "按设备类型分组统计")
    private List<Map<String, Object>> typeDistribution;

    @Schema(description = "设备列表")
    private List<Map<String, Object>> list;
}
