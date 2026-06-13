package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 使用类型枚举
 *
 * @author Matai
 * @date 2025-01-22
 */
public enum PropertyUseType {

    GENERAL(1, "通用属性"),
    MATERIAL(2, "原料类型"),
    INTERMEDIATE(3, "中间体类型");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    PropertyUseType(Integer code, String desc) {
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
    public static PropertyUseType of(Integer code) {
        for (PropertyUseType type : PropertyUseType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static PropertyUseType of(String desc) {
        for (PropertyUseType type : PropertyUseType.values()) {
            if (type.desc.equals(desc)) {
                return type;
            }
        }
        return null;
    }
}