package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 延期审批数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "延期审批数据传输对象")
public class DelayApproveDto {

    @NotNull(message = "延期记录ID不能为空")
    @Schema(description = "延期记录ID")
    private Long delayRecordId;

    @NotBlank(message = "审批结论不能为空")
    @Size(max = 50, message = "审批结论最大长度为50字符")
    @Schema(description = "审批结论（通过/驳回）")
    private String conclusion;

    @Size(max = 2000, message = "审批意见最大长度为2000字符")
    @Schema(description = "审批意见（可选）")
    private String opinion;
}
