package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 连接状态枚举
 *
 * @author Matai
 * @date 2026-02-26
 */
@Getter
@AllArgsConstructor
public enum ConnectionStatusEnum implements BaseEnum {
    /** 在线 */
    ONLINE(1),
    /** 离线 */
    OFFLINE(2),
    /** 异常 */
    ABNORMAL(3),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    public static ConnectionStatusEnum of(Integer code) {
        for (ConnectionStatusEnum status : ConnectionStatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
