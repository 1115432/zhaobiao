package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调试类型枚举
 *
 * @author Matai
 * @date 2026-02-26
 */
@Getter
@AllArgsConstructor
public enum DebugTypeEnum implements BaseEnum {
    /** 新设备投用 */
    NEW_DEVICE(1),
    /** 定期校准 */
    PERIODIC_CALIBRATION(2),
    /** 维修后复检 */
    POST_REPAIR(3),
    /** 异常触发 */
    ABNORMAL_TRIGGER(4),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    public static DebugTypeEnum of(Integer code) {
        for (DebugTypeEnum type : DebugTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
