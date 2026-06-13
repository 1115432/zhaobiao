package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 测试类型枚举
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Getter
@AllArgsConstructor
public enum TestTypeEnum implements BaseEnum {

    /**
     * 开机
     */
    START_UP(1, "开机"),

    /**
     * 换型
     */
    CHANGE_TYPE(2, "换型"),

    /**
     * 正常生产
     */
    NORMAL_PRODUCTION(3, "正常生产");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String chineseName;

    /**
     * 根据code获取枚举
     */
    public static TestTypeEnum of(Integer code) {
        for (TestTypeEnum type : TestTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
