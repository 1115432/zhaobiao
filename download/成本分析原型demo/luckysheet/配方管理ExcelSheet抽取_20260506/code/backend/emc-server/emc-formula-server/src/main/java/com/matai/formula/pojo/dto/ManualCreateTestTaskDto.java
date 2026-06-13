package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 手工创建测试任务DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "手工创建测试任务DTO")
public class ManualCreateTestTaskDto {

    @Schema(description = "配方订单ID")
    @NotNull(message = "配方订单ID不能为空")
    private Long formulaOrderId;

    @Schema(description = "工序任务ID")
    private Long processTaskId;

    @Schema(description = "测试类型: start_up/shutdown/routine/special")
    @NotBlank(message = "测试类型不能为空")
    private String testType;

    @Schema(description = "测试备注")
    private String testRemarks;

    @Schema(description = "初始检测指标项列表")
    private List<IndicatorItem> indicators;
}
