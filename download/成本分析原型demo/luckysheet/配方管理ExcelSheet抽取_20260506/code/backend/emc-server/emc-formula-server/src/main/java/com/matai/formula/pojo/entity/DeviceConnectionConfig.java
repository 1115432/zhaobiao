package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.ConnectionStatusEnum;
import com.matai.formula.enums.ProtocolTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 设备对接配置实体
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_device_connection_config")
@Accessors(chain = true)
public class DeviceConnectionConfig extends BaseEntity {

    /** 设备ID */
    private Long equipmentId;

    /** 通信协议：1-Modbus TCP，2-Modbus RTU，3-OPC UA，4-TCP Socket，5-HTTP REST，6-MQTT */
    private ProtocolTypeEnum protocolType;

    /** 通信地址 */
    private String host;

    /** 端口号 */
    private Integer port;

    /** 连接状态：1-在线，2-离线，3-异常 */
    private ConnectionStatusEnum connectionStatus;

    /** 采集频率（秒） */
    private Integer collectFrequency;

    /** 扩展配置（JSON） */
    private String extraConfig;

    /** 最后在线时间 */
    private LocalDateTime lastOnlineTime;
}
