package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author HuYiBao
 * @date 2025/9/24 14:43
 * @description
 */
@Getter
@AllArgsConstructor
public enum ProcessTaskOrderType implements BaseEnum{

    // 常规任务
    COMMONS(-1, "常规任务"),
    // 配方单
    FORMULA(1, "配方单"),
    // 中间体单
    INTERMEDIATE(2, "中间体单"),
    // 打饼需求单
    CAKE_REQUIREMENT(3, "打饼需求单"),
    ;
    @EnumValue
    @JsonValue
    private final Integer code;
    private final String chineseName;


    /**
     * 根据code获取枚举
     */
    public static ProcessTaskOrderType of(Integer code) {
        for (ProcessTaskOrderType type : ProcessTaskOrderType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

}
