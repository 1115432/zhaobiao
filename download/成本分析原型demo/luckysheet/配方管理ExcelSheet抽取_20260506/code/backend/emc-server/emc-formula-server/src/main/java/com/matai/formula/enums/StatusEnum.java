package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 通用状态枚举
 *
 * @author Matai
 * @date 2025-08-04
 */
public enum StatusEnum {

    DRAFT(0, "草稿"),
    ENABLED(1, "启用"),
    DISABLED(2, "禁用");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String desc;

    StatusEnum(Integer code, String desc) {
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
    public static StatusEnum of(Integer code) {
        for (StatusEnum status : StatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 根据描述获取枚举
     */
    public static StatusEnum of(String desc) {
        for (StatusEnum status : StatusEnum.values()) {
            if (status.desc.equals(desc)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 是否为启用状态
     */
    public static boolean isEnabled(Integer code) {
        return ENABLED.code.equals(code);
    }

    /**
     * 是否为草稿状态
     */
    public static boolean isDraft(Integer code) {
        return DRAFT.code.equals(code);
    }
}
