package com.matai.formula.pojo.dto;

import com.matai.formula.enums.DebugTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 发起调试请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "发起调试请求参数")
public class ScaleDebugCreateDto {

    @Schema(description = "设备ID")
    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @Schema(description = "调试类型")
    @NotNull(message = "调试类型不能为空")
    private DebugTypeEnum debugType;

    @Schema(description = "标准砝码编号")
    private String weightCode;

    @Schema(description = "零点偏差值")
    private BigDecimal zeroDeviation;

    @Schema(description = "量程校准数据JSON")
    private String rangeCalibrationData;

    @Schema(description = "允许误差范围")
    @NotNull(message = "允许误差范围不能为空")
    private BigDecimal toleranceRange;

    @Schema(description = "环境温度")
    private BigDecimal envTemperature;

    @Schema(description = "环境湿度")
    private BigDecimal envHumidity;

    @Schema(description = "调试人ID")
    @NotNull(message = "调试人ID不能为空")
    private Long debugBy;

    @Schema(description = "备注")
    private String remark;
}
