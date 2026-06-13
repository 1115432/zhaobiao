package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 最终可溶性测试数据
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "最终可溶性测试数据")
public class FinalSolubilityTestData {
    
    @Schema(description = "重量选择")
    private String weightSelection;
    
    @Schema(description = "自定义重量")
    private String weightCustom;
    
    @Schema(description = "筛网数目")
    private String meshNumber;
    
    @Schema(description = "测试数据表格")
    private Map<String, String> testDataTable;
    
    @Schema(description = "等级判定")
    private String gradeJudgment;
    
    @Schema(description = "总不溶物")
    private String totalInsoluble;
}
