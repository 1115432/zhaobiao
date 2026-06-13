package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 删除状态枚举
 *
 * @author Matai
 * @date 2025-08-04
 */
public enum DeletedEnum {

    NOT_DELETED(0, "未删除"),
    DELETED(1, "已删除");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String desc;

    DeletedEnum(Integer code, String desc) {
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
    public static DeletedEnum of(Integer code) {
        for (DeletedEnum deleted : DeletedEnum.values()) {
            if (deleted.code.equals(code)) {
                return deleted;
            }
        }
        return null;
    }

    /**
     * 是否已删除
     */
    public static boolean isDeleted(Integer code) {
        return DELETED.code.equals(code);
    }

    /**
     * 是否未删除
     */
    public static boolean isNotDeleted(Integer code) {
        return NOT_DELETED.code.equals(code);
    }
}
