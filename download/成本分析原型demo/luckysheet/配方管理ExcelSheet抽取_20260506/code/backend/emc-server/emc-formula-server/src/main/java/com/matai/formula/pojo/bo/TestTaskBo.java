package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 测试任务业务对象
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "测试任务业务对象")
public class TestTaskBo {
    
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
    private Date testStartTime;
    
    @Schema(description = "测试结束时间")
    private Date testEndTime;
    
    @Schema(description = "设备名称")
    private String equipmentName;
    
    @Schema(description = "操作员姓名")
    private String operatorName;
    
    @Schema(description = "总体测试结果")
    private String overallResult;
    
    @Schema(description = "生产进度")
    private String productionProgress;
    
    @Schema(description = "下单人")
    private String orderBy;
    
    @Schema(description = "下单人ID")
    private Long orderById;
    
    @Schema(description = "下单日期")
    private Date orderDate;

    @Schema(description = "配方单产量")
    private Double orderOutput;

    @Schema(description = "产品名称")
    private String productName;
}
