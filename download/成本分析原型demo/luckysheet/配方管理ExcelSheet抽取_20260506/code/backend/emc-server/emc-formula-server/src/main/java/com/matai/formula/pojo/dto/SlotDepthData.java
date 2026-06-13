package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 槽深数据
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "槽深数据")
public class SlotDepthData {
    
    @Schema(description = "槽深1")
    private BigDecimal depth1;
    
    @Schema(description = "槽深2")
    private BigDecimal depth2;
    
    @Schema(description = "槽深3")
    private BigDecimal depth3;
    
    @Schema(description = "槽深4")
    private BigDecimal depth4;
    
    @Schema(description = "槽深5")
    private BigDecimal depth5;
}
