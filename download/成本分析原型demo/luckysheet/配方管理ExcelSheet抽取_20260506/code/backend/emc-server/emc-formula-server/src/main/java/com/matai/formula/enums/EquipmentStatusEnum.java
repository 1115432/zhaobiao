package com.matai.formula.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备状态枚举
 *
 * @author HuYiBao
 * @data 2025/9/3 14:09
 * @description
 */
@Getter
@AllArgsConstructor
public enum EquipmentStatusEnum implements BaseEnum {
    // 正常使用
    NORMAL(1),
    // 保养中
    MAINTENANCE(2),
    // 维修中
    REPAIRING(3),
    // 故障待修
    WAITING_REPAIR(4),
    // 停用
    DISABLED(5),
    // 已报废
    SCRAPPED(6),
    ;

    @EnumValue
    @JsonValue
    private final Integer code;

    /**
     * 根据code获取枚举
     */
    public static EquipmentStatusEnum of(Integer code) {
        for (EquipmentStatusEnum status : EquipmentStatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

}
