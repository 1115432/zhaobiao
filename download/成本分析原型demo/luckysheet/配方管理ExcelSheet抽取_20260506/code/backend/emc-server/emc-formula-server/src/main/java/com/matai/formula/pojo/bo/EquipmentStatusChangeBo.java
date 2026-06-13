package com.matai.formula.pojo.bo;

import com.matai.formula.enums.EquipmentStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设备状态变更请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "设备状态变更请求参数")
public class EquipmentStatusChangeBo {

    @Schema(description = "设备ID")
    @NotNull(message = "设备ID不能为空")
    private Long id;

    @Schema(description = "目标状态")
    @NotNull(message = "目标状态不能为空")
    private EquipmentStatusEnum targetStatus;

    @Schema(description = "变更原因")
    private String reason;
}
