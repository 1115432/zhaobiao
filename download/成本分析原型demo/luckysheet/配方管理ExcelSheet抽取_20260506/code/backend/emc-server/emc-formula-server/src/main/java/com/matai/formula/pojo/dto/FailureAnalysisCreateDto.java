package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 失效分析创建DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "失效分析创建DTO")
public class FailureAnalysisCreateDto {

    @Schema(description = "失效类型：abnormal_sample/customer_return/production_abnormal", required = true)
    @NotBlank(message = "失效类型不能为空")
    private String failureType;

    @Schema(description = "严重程度：mild/normal/severe", required = true)
    @NotBlank(message = "严重程度不能为空")
    private String severity;

    @Schema(description = "关联配方ID", required = true)
    @NotNull(message = "关联配方ID不能为空")
    private Long formulaId;

    @Schema(description = "配方版本")
    private String formulaVersion;

    @Schema(description = "关联批次号")
    private String batchNo;

    @Schema(description = "失效现象描述")
    private String failureDescription;

    @Schema(description = "分析人ID")
    private Long analystId;
}
