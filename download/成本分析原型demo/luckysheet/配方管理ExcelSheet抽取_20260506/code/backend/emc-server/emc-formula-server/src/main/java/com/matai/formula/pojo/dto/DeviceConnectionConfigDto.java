package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProtocolTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 对接配置保存/更新请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "设备对接配置请求参数")
public class DeviceConnectionConfigDto {

    @Schema(description = "配置ID（更新时必填）")
    private Long id;

    @Schema(description = "设备ID")
    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @Schema(description = "通信协议")
    @NotNull(message = "通信协议不能为空")
    private ProtocolTypeEnum protocolType;

    @Schema(description = "通信地址")
    @NotNull(message = "通信地址不能为空")
    @Size(max = 30, message = "通信地址不能超过30个字符")
    private String host;

    @Schema(description = "端口号")
    @NotNull(message = "端口号不能为空")
    private Integer port;

    @Schema(description = "采集频率（秒）")
    private Integer collectFrequency;

    @Schema(description = "扩展配置JSON")
    private String extraConfig;
}
