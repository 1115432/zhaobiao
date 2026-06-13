package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通信协议枚举
 *
 * @author Matai
 * @date 2026-02-26
 */
@Getter
@AllArgsConstructor
public enum ProtocolTypeEnum implements BaseEnum {
    MODBUS_TCP(1),
    MODBUS_RTU(2),
    OPC_UA(3),
    TCP_SOCKET(4),
    HTTP_REST(5),
    MQTT(6),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    public static ProtocolTypeEnum of(Integer code) {
        for (ProtocolTypeEnum type : ProtocolTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
