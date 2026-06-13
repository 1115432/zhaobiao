package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工序任务类型枚举
 *
 * @author HuYiBao
 * @date 2025/9/24 14:14
 * @description
 */
@Getter
@AllArgsConstructor
public enum ProcessTaskTypeEnum implements BaseEnum{

    // 球磨称重 - 需要验证
    BALL_MILLING_WEIGHING(1, "球磨称重", true),
    // 球磨
    BALL_MILLING(2, "球磨", false),
    // 高搅称重 - 需要验证
    HIGH_SPEED_MIXING_WEIGHING(3, "高搅称重", true),
    // 高搅
    HIGH_SPEED_MIXING(4, "高搅", false),
    // 分散
    DISPERSION(5, "分散", false),
    // 挤出
    EXTRUSION(6, "挤出", false),
    // 离心
    CENTRIFUGATION(7, "离心", false),
    // 磁选（编码 8：按 task_type 排序时位于离心之后、后混之前）
    MAGNETIC_SEPARATION(8, "磁选", false),
    // 后混
    POST_MIXING(9, "后混", false),
    // 中间体配料 - 需要验证
    INTERMEDIATE_BATCHING(10, "中间体配料", true),
    // 中间体生产
    INTERMEDIATE_PRODUCTION(11, "中间体生产", false),
    // 球磨机清机 - 需要验证
    BALL_MILL_CLEANING(12, "球磨机清机", true),
    // 高搅清机 - 需要验证
    HIGH_SPEED_MIXING_CLEANING(13, "高搅清机", true),
    // 分散机清机 - 需要验证
    DISPERSION_CLEANING(14, "分散机清机", true),
    // 挤出清机 - 需要验证
    EXTRUSION_CLEANING(15, "挤出清机", true),
    // 粉碎机清机 - 需要验证
    CRUSHER_CLEANING(16, "粉碎机清机", true),
    // 后混仓清机 - 需要验证
    POST_MIXING_BIN_CLEANING(17, "后混仓清机", true),
    // 磁选清机 - 需要验证
    MAGNETIC_SEPARATION_CLEANING(18, "磁选清机", true),
    // 除尘 - 需要验证
    DUST_REMOVAL(19, "除尘", true),
    // 设备保养 - 需要验证
    EQUIPMENT_MAINTENANCE(20, "设备保养", true),
    // 打饼
    CAKE_PRESSING(21, "打饼", false);

    @EnumValue
    @JsonValue
    private final Integer code;
    
    /**
     * 中文名称
     */
    private final String chineseName;

    /**
     * 是否需要验证
     */
    private final boolean needVerification;

    /**
     * 根据code获取枚举
     */
    public static ProcessTaskTypeEnum of(Integer code) {
        for (ProcessTaskTypeEnum type : ProcessTaskTypeEnum.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

}
