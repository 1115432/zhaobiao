package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 分时指标检测记录
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "分时指标检测记录")
public class TimeBasedDetectionRecord {
    
    @Schema(description = "检测时间")
    private String detectionTime;
    
    @Schema(description = "胶化时间")
    private BigDecimal gelationTime;
    
    @Schema(description = "流动长度")
    private BigDecimal flowLength;
    
    @Schema(description = "记录ID")
    private String recordId;
}
