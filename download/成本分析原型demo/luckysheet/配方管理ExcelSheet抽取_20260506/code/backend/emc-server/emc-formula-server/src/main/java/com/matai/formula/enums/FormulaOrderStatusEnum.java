package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 配方单/中间体单状态枚举
 *
 * @author HuYiBao
 * @date 2025/9/24 17:14
 * @description
 */
@Getter
@AllArgsConstructor
public enum FormulaOrderStatusEnum implements BaseEnum {

    // 待排产
    PENDING(1),
    // 挂起中
    SUSPENDED(2),
    // 生产中
    IN_PRODUCTION(3),
    // 已完成
    COMPLETED(4),
    // 配方单/中间体单待分解
    WAIT_SPLIT(5),
    // 已归档
    HAS_ARCHIVED(7),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    /**
     * 根据code获取枚举
     */
    public static FormulaOrderStatusEnum of(Integer code) {
        for (FormulaOrderStatusEnum type : FormulaOrderStatusEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

}
