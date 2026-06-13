package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 样品登记DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "样品登记DTO")
public class LabSampleRegisterDto {

    @Schema(description = "样品名称", required = true)
    @NotBlank(message = "样品名称不能为空")
    private String sampleName;

    @Schema(description = "关联配方ID", required = true)
    @NotNull(message = "关联配方ID不能为空")
    private Long formulaId;

    @Schema(description = "配方版本")
    private String formulaVersion;

    @Schema(description = "送样人ID")
    private Long senderId;

    @Schema(description = "样品数量")
    private Integer sampleQty;

    @Schema(description = "预计完成时间")
    private LocalDateTime expectedCompleteTime;

    @Schema(description = "备注")
    private String remark;
}
