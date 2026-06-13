package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工序单状态枚举
 *
 * @author Matai
 * @date 2026-02-26
 */
@Getter
@AllArgsConstructor
public enum ProcessOrderStatusEnum implements BaseEnum {
    /** 待打印 */
    PENDING_PRINT(1),
    /** 已打印 */
    PRINTED(2),
    /** 已作废 */
    VOIDED(3),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    public static ProcessOrderStatusEnum of(Integer code) {
        for (ProcessOrderStatusEnum status : ProcessOrderStatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
