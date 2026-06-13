package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 延期申请数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "延期申请数据传输对象")
public class DelayApplyDto {

    @NotBlank(message = "业务类型不能为空")
    @Size(max = 50, message = "业务类型最大长度为50字符")
    @Schema(description = "业务类型（STAGE/FORM）")
    private String bizType;

    @NotNull(message = "业务ID不能为空")
    @Schema(description = "业务ID")
    private Long bizId;

    @NotBlank(message = "延期原因不能为空")
    @Schema(description = "延期原因")
    private String delayReason;

    @Schema(description = "附件UUID列表（可选）")
    private List<String> attachmentUuids;
}
