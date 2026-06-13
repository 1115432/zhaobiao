package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 最终指标检测记录
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "最终指标检测记录")
public class FinalIndicatorDetectionRecord {
    
    @Schema(description = "检测时间")
    private String detectionTime;
    
    @Schema(description = "胶化时间")
    private BigDecimal gelationTime;
    
    @Schema(description = "流动长度")
    private BigDecimal flowLength;
    
    @Schema(description = "检测设备ID")
    private Long detectionEquipmentId;
    
    @Schema(description = "检测设备名称")
    private String detectionEquipmentName;
    
    @Schema(description = "检测人员ID")
    private Long detectionPersonnelId;
    
    @Schema(description = "检测人员姓名")
    private String detectionPersonnelName;
    
    @Schema(description = "记录ID")
    private String recordId;
}
