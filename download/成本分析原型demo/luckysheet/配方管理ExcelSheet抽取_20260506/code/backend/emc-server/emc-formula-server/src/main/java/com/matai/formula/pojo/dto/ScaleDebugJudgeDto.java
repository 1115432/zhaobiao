package com.matai.formula.pojo.dto;

import com.matai.formula.enums.DebugResultEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 判定调试结果请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "判定调试结果请求参数")
public class ScaleDebugJudgeDto {

    @Schema(description = "调试记录ID")
    @NotNull(message = "调试记录ID不能为空")
    private Long id;

    @Schema(description = "判定结果")
    @NotNull(message = "判定结果不能为空")
    private DebugResultEnum debugResult;

    @Schema(description = "不合格原因（不合格时必填）")
    private String failReason;
}
