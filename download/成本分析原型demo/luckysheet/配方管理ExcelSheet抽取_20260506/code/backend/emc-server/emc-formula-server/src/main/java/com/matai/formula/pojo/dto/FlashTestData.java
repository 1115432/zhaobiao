package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 飞边测试数据
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "飞边测试数据")
public class FlashTestData {
    
    @Schema(description = "批号管理")
    private Map<String, String> batchNumbers;
    
    @Schema(description = "标准范围数据")
    private Map<String, BigDecimal> standardRangeData;
    
    @Schema(description = "检测记录列表")
    private List<FlashTestRecord> records;
    
    @Schema(description = "平均值")
    private Map<String, BigDecimal> averageValues;
}
