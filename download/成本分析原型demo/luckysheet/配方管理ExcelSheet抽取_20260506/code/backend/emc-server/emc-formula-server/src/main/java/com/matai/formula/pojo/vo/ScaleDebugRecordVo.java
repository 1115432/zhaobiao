package com.matai.formula.pojo.vo;

import com.matai.formula.enums.DebugResultEnum;
import com.matai.formula.enums.DebugTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电子秤调试记录视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "电子秤调试记录视图对象")
public class ScaleDebugRecordVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "调试编号")
    private String debugCode;

    @Schema(description = "设备ID")
    private Long equipmentId;

    @Schema(description = "设备名称")
    private String equipmentName;

    @Schema(description = "设备编号")
    private String equipmentCode;

    @Schema(description = "工位ID")
    private Long workstationId;

    @Schema(description = "工位名称")
    private String workstationName;

    @Schema(description = "调试类型")
    private DebugTypeEnum debugType;

    @Schema(description = "标准砝码编号")
    private String weightCode;

    @Schema(description = "零点偏差值")
    private BigDecimal zeroDeviation;

    @Schema(description = "量程校准数据JSON")
    private String rangeCalibrationData;

    @Schema(description = "允许误差范围")
    private BigDecimal toleranceRange;

    @Schema(description = "调试结果")
    private DebugResultEnum debugResult;

    @Schema(description = "不合格原因")
    private String failReason;

    @Schema(description = "环境温度")
    private BigDecimal envTemperature;

    @Schema(description = "环境湿度")
    private BigDecimal envHumidity;

    @Schema(description = "调试人ID")
    private Long debugBy;

    @Schema(description = "调试时间")
    private LocalDateTime debugTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
