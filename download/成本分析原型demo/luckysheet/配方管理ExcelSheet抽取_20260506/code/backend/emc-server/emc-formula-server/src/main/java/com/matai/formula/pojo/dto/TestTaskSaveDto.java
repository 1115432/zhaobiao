package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 测试任务保存DTO
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "测试任务保存DTO")
public class TestTaskSaveDto {
    
    @Schema(description = "测试任务ID", required = true)
    @NotNull(message = "测试任务ID不能为空")
    private Long testTaskId;
    
    @Schema(description = "分时指标检测数据")
    private TimeBasedDetectionData timeBasedDetection;
    
    @Schema(description = "最终可溶性测试数据")
    private FinalSolubilityTestData finalSolubilityTest;
    
    @Schema(description = "最终指标检测数据")
    private FinalIndicatorDetectionData finalIndicatorDetection;
    
    @Schema(description = "飞边测试数据")
    private FlashTestData flashTest;
    
    @Schema(description = "热硬度测试数据")
    private ThermalHardnessTestData thermalHardnessTest;
    
    @Schema(description = "总体测试结果")
    private String overallResult;
    
    @Schema(description = "测试备注")
    private String testRemarks;
    
    @Schema(description = "检测结论")
    private String testConclusion;
}
