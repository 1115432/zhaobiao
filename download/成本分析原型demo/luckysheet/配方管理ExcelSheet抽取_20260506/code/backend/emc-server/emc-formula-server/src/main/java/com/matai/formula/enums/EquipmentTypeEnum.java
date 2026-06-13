package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备类型枚举
 *
 * @author HuYiBao
 * @data 2025/9/3 14:09
 * @description
 */
@Getter
@AllArgsConstructor
public enum EquipmentTypeEnum implements BaseEnum {
    // 称重
    WEIGHING(1),
    // 球磨
    BALL_MILLING(2),
    // 高搅
    HIGH_SPEED_MIXING(3),
    // 分散
    DISPERSION(4),
    // 挤出
    EXTRUSION(5),
    // 离心
    CENTRIFUGATION(6),
    // 后混
    POST_MIXING(7),
    // 磁选
    MAGNETIC_SEPARATION(8),
    // 中间体生产
    INTERMEDIATE_PRODUCTION(9),
    // 检测压机
    TEST_PRESS(10);

    @EnumValue
    @JsonValue
    private final Integer code;

    /**
     * 根据code获取枚举
     */
    public static EquipmentTypeEnum of(Integer code) {
        for (EquipmentTypeEnum status : EquipmentTypeEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

}
