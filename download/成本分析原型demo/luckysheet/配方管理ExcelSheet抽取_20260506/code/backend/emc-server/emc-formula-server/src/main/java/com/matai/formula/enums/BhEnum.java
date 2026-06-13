package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * B/H类型枚举
 *
 * @author Matai
 * @date 2025-08-04
 */
public enum BhEnum {

    BALL_MILL(1, "球磨"),
    LIQUID(2, "液体"),
    SOLID(3, "固体");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String desc;

    BhEnum(Integer code, String desc) {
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
    public static BhEnum of(Integer code) {
        for (BhEnum type : BhEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static BhEnum of(String desc) {
        for (BhEnum type : BhEnum.values()) {
            if (type.desc.equals(desc)) {
                return type;
            }
        }
        return null;
    }
}
