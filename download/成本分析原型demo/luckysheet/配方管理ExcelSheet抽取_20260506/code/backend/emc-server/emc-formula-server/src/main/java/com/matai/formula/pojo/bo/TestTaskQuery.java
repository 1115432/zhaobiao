package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 测试任务查询对象
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "测试任务查询对象")
@Accessors(chain = true)
public class TestTaskQuery extends BaseQuery {
    
    @Schema(description = "订单编码，支持模糊查询")
    private String orderCode;
    
    @Schema(description = "配方名称，支持模糊查询")
    private String formulaName;
    
    @Schema(description = "生产批号，支持模糊查询")
    private String productionBatch;
    
    @Schema(description = "测试状态，精确匹配")
    private String testStatus;
    
    @Schema(description = "测试类型，精确匹配")
    private String testType;
    
    @Schema(description = "测试员ID，精确匹配")
    private Long testerId;
    
    @Schema(description = "开始时间-起始")
    private LocalDateTime startTimeBegin;
    
    @Schema(description = "开始时间-结束")
    private LocalDateTime startTimeEnd;

    @Schema(description = "总体测试结果，精确匹配（pass/fail）")
    private String overallResult;
}
