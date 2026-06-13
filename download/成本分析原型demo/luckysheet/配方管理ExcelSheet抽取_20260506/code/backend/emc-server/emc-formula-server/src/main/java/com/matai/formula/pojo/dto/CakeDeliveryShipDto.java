package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发货登记DTO
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
public class CakeDeliveryShipDto {

    @NotNull(message = "发货记录ID不能为空")
    private Long deliveryId;

    @NotBlank(message = "运输方式不能为空")
    @Size(max = 10, message = "运输方式长度不能超过10")
    private String transportMethod;

    @Size(max = 15, message = "快递公司名称长度不能超过15")
    private String expressName;

    @Size(max = 30, message = "快递单号长度不能超过30")
    private String trackingNo;

    @Size(max = 15, message = "司机姓名长度不能超过15")
    private String driverName;

    @Size(max = 10, message = "车牌号码长度不能超过10")
    private String plateNo;
}
