package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞边测试记录
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "飞边测试记录")
public class FlashTestRecord {
    
    @Schema(description = "标准范围")
    private String standardRange;
    
    @Schema(description = "检测时间")
    private String detectionTime;
    
    @Schema(description = "槽深数据")
    private SlotDepthData slotDepthData;
    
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
