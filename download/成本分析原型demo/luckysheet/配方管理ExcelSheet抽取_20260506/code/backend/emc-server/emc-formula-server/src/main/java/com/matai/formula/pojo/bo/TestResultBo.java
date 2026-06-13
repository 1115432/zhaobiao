package com.matai.formula.pojo.bo;

import com.matai.formula.pojo.dto.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 测试结果业务对象
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "测试结果业务对象")
public class TestResultBo {
    
    @Schema(description = "测试任务ID")
    private String id;
    
    @Schema(description = "测试任务编码")
    private String testTaskCode;
    
    @Schema(description = "配方订单ID")
    private String formulaOrderId;
    
    @Schema(description = "工序任务ID")
    private String processTaskId;
    
    @Schema(description = "订单编码")
    private String orderCode;
    
    @Schema(description = "配方名称")
    private String formulaName;
    
    @Schema(description = "生产批号")
    private String productionBatch;
    
    @Schema(description = "测试类型")
    private String testType;
    
    @Schema(description = "测试状态")
    private String testStatus;
    
    @Schema(description = "测试人员ID")
    private String testerId;
    
    @Schema(description = "测试人员姓名")
    private String testerName;
    
    @Schema(description = "测试开始时间")
    private LocalDateTime testStartTime;
    
    @Schema(description = "测试结束时间")
    private LocalDateTime testEndTime;
    
    @Schema(description = "测试时长")
    private String testDuration;
    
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

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "下单人")
    private String orderBy;

    @Schema(description = "配方单产量")
    private Double orderOutput;
    
    @Schema(description = "分时指标检测值是否可编辑（true=可编辑，false=只读）")
    private Boolean timeBasedDetectionEditable;
}
