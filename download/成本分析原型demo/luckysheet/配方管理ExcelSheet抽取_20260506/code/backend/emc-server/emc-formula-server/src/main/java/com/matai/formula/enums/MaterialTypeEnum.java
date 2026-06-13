package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 原料类型枚举
 *
 * @author Matai
 * @date 2025-08-04
 */
public enum MaterialTypeEnum {

    RAW_MATERIAL(1, "原料"),
    INTERMEDIATE(2, "中间体");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String desc;

    MaterialTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     */
    public static MaterialTypeEnum of(Integer code) {
        for (MaterialTypeEnum type : MaterialTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static MaterialTypeEnum of(String desc) {
        for (MaterialTypeEnum type : MaterialTypeEnum.values()) {
            if (type.desc.equals(desc)) {
                return type;
            }
        }
        return null;
    }
}
