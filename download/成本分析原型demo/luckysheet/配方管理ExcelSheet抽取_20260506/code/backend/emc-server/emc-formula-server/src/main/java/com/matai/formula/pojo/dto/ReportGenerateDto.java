package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 生成简报请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "生成简报请求参数")
public class ReportGenerateDto {

    @Schema(description = "统计开始时间")
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "统计结束时间")
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
