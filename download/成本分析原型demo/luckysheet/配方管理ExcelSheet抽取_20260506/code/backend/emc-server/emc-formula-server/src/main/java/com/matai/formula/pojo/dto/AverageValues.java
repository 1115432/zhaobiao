package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 平均值
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "平均值")
public class AverageValues {
    
    @Schema(description = "平均胶化时间")
    private BigDecimal avgGelationTime;
    
    @Schema(description = "平均流动长度")
    private BigDecimal avgFlowLength;
}
