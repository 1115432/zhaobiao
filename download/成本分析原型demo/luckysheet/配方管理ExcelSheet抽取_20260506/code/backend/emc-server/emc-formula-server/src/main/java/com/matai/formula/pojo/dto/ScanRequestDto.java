package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 扫码请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "扫码请求参数")
public class ScanRequestDto {

    @Schema(description = "扫描内容（条码原始数据）")
    @NotBlank(message = "扫描内容不能为空")
    private String scanContent;

    @Schema(description = "当前工位ID")
    @NotNull(message = "工位ID不能为空")
    private Long workstationId;
}
