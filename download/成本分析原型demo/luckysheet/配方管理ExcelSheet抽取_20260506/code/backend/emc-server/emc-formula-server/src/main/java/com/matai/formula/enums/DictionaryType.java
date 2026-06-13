package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 字典类型枚举
 *
 * @author assistant
 * @date 2024/3/21
 */
public enum DictionaryType {

    DICT(1, "字典"),
    ENUM(2, "枚举值");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String desc;

    DictionaryType(Integer code, String desc) {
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
    public static DictionaryType of(Integer code) {
        for (DictionaryType type : DictionaryType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static DictionaryType of(String desc) {
        for (DictionaryType type : DictionaryType.values()) {
            if (type.desc.equals(desc)) {
                return type;
            }
        }
        return null;
    }
}