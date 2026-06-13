package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 失效分析查询DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "失效分析查询DTO")
public class FailureAnalysisQueryDto extends BaseQuery {

    @Schema(description = "案例编号，支持模糊查询")
    private String caseCode;

    @Schema(description = "失效类型")
    private String failureType;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "分析状态")
    private String analysisStatus;

    @Schema(description = "关联配方ID")
    private Long formulaId;
}
