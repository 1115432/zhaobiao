package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 属性类型枚举
 *
 * @author Matai
 * @date 2025-01-22
 */
public enum PropertyType {

    NUMERIC(1, "数值"),
    TEXT(2, "单行文本");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    PropertyType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public Integer value() {
        return code;
    }

    /**
     * 根据code获取枚举
     */
    public static PropertyType of(Integer code) {
        for (PropertyType type : PropertyType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static PropertyType of(String desc) {
        for (PropertyType type : PropertyType.values()) {
            if (type.desc.equals(desc)) {
                return type;
            }
        }
        return null;
    }
}