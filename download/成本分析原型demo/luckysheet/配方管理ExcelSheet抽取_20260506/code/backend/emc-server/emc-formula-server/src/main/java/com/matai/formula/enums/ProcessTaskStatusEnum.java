package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工序任务状态枚举
 *
 * @author HuYiBao
 * @date 2025/9/24 14:14
 * @description
 */
@Getter
@AllArgsConstructor
public enum ProcessTaskStatusEnum implements BaseEnum{

    // 待排产
    PENDING(1, "待排产"),
    // 挂起中
    SUSPENDED(2, "挂起中"),
    // 生产中
    IN_PRODUCTION(3, "生产中"),
    // 已完成
    COMPLETED(4, "已完成"),
    // 已取消
    CANCELED(5, "已取消"),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String chineseName;

    /**
     * 根据code获取枚举
     */
    public static ProcessTaskStatusEnum of(Integer code) {
        for (ProcessTaskStatusEnum type : ProcessTaskStatusEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

}
