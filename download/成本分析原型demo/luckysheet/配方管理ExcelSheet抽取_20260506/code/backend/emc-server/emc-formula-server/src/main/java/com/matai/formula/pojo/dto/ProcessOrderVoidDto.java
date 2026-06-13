package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 作废工序单请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "作废工序单请求参数")
public class ProcessOrderVoidDto {

    @Schema(description = "工序单ID")
    @NotNull(message = "工序单ID不能为空")
    private Long id;

    @Schema(description = "作废原因")
    @NotBlank(message = "作废原因不能为空")
    private String voidReason;
}
