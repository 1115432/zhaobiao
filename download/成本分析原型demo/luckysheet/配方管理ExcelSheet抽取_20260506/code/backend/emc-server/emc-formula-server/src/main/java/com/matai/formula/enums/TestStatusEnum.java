package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 测试状态枚举
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Getter
@AllArgsConstructor
public enum TestStatusEnum implements BaseEnum {

    /**
     * 待测试
     */
    PENDING_TEST(1, "待测试"),

    /**
     * 测试中
     */
    TESTING(2, "测试中"),

    /**
     * 已完成
     */
    COMPLETED(3, "已完成");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String chineseName;

    /**
     * 根据code获取枚举
     */
    public static TestStatusEnum of(Integer code) {
        for (TestStatusEnum status : TestStatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
