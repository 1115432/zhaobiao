package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 报告审核数据传输对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告审核数据传输对象")
public class ReportAuditDto {

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果：1-通过 2-驳回")
    private Integer auditResult;

    @Schema(description = "质量复核（附加电子签章并归档）：0-否 1-是")
    private Integer qualityCheck;

    @Size(max = 500, message = "驳回原因最大长度为500字符")
    @Schema(description = "驳回原因（驳回时必填）")
    private String rejectReason;
}
