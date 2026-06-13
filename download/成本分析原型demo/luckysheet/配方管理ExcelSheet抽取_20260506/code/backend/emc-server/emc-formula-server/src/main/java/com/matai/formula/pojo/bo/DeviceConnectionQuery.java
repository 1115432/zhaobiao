package com.matai.formula.pojo.bo;

import com.matai.formula.enums.ConnectionStatusEnum;
import com.matai.formula.enums.ProtocolTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 设备连接分页查询参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "设备连接查询对象")
@Accessors(chain = true)
public class DeviceConnectionQuery extends BaseQuery {

    @Schema(description = "设备名称（模糊查询）")
    private String equipmentName;

    @Schema(description = "通信协议")
    private ProtocolTypeEnum protocolType;

    @Schema(description = "连接状态")
    private ConnectionStatusEnum connectionStatus;
}
