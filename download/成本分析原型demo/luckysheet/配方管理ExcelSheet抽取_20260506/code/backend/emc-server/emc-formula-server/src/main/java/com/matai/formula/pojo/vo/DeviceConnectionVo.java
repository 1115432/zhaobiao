package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ConnectionStatusEnum;
import com.matai.formula.enums.ProtocolTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备连接视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "设备连接视图对象")
public class DeviceConnectionVo {

    @Schema(description = "配置ID")
    private Long id;

    @Schema(description = "设备ID")
    private Long equipmentId;

    @Schema(description = "设备名称")
    private String equipmentName;

    @Schema(description = "设备编号")
    private String equipmentCode;

    @Schema(description = "通信协议")
    private ProtocolTypeEnum protocolType;

    @Schema(description = "通信地址")
    private String host;

    @Schema(description = "端口号")
    private Integer port;

    @Schema(description = "连接状态")
    private ConnectionStatusEnum connectionStatus;

    @Schema(description = "采集频率（秒）")
    private Integer collectFrequency;

    @Schema(description = "最后在线时间")
    private LocalDateTime lastOnlineTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
