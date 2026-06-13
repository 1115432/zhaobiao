package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 热硬度测试数据
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "热硬度测试数据")
public class ThermalHardnessTestData {
    
    @Schema(description = "批号")
    private String batchNumber;
    
    @Schema(description = "检测记录列表")
    private List<ThermalHardnessTestRecord> records;
    
    @Schema(description = "平均值")
    private Map<String, BigDecimal> averageValues;
}
