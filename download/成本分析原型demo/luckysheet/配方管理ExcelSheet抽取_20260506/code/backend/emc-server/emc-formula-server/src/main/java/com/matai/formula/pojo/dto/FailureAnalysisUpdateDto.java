package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 失效分析更新DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "失效分析更新DTO")
public class FailureAnalysisUpdateDto {

    @Schema(description = "根本原因")
    private String rootCause;

    @Schema(description = "直接原因")
    private String directCause;

    @Schema(description = "管理原因")
    private String managementCause;

    @Schema(description = "改进建议")
    private String improvementSuggestion;
}
