package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分时指标检测数据
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "分时指标检测数据")
public class TimeBasedDetectionData {
    
    @Schema(description = "检测记录列表")
    private List<TimeBasedDetectionRecord> records;
}
