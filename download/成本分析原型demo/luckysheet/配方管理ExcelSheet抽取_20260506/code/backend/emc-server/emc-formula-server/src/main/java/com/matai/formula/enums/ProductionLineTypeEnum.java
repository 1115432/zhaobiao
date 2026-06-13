package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 产线类型枚举
 *
 * @author AI
 * @date 2025-12-09
 */
@Getter
@AllArgsConstructor
public enum ProductionLineTypeEnum implements BaseEnum {

    /**
     * 挤出线
     */
    EXTRUSION(1, "extrusion", "挤出线"),

    /**
     * 球磨线
     */
    BALL_MILL(2, "ball_mill", "球磨线"),

    /**
     * 中间体产线
     */
    INTERMEDIATE(3, "intermediate", "中间体产线");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String value;

    private final String chineseName;

    /**
     * 根据code获取枚举
     */
    public static ProductionLineTypeEnum of(Integer code) {
        for (ProductionLineTypeEnum type : ProductionLineTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据value获取枚举
     */
    public static ProductionLineTypeEnum ofValue(String value) {
        for (ProductionLineTypeEnum type : ProductionLineTypeEnum.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        return null;
    }
}
