package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 扫码核对DTO
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
public class CakeDeliveryScanDto {

    @NotNull(message = "发货记录ID不能为空")
    private Long deliveryId;

    @NotBlank(message = "饼料标签扫码值不能为空")
    private String scanMaterialCode;

    @NotBlank(message = "外包装标签扫码值不能为空")
    private String scanPackageCode;
}
