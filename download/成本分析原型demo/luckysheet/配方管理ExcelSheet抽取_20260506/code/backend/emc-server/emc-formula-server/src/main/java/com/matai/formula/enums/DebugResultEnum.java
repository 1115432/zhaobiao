package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调试结果枚举
 *
 * @author Matai
 * @date 2026-02-26
 */
@Getter
@AllArgsConstructor
public enum DebugResultEnum implements BaseEnum {
    /** 合格 */
    QUALIFIED(1),
    /** 不合格 */
    UNQUALIFIED(2),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    public static DebugResultEnum of(Integer code) {
        for (DebugResultEnum result : DebugResultEnum.values()) {
            if (result.code.equals(code)) {
                return result;
            }
        }
        return null;
    }
}
