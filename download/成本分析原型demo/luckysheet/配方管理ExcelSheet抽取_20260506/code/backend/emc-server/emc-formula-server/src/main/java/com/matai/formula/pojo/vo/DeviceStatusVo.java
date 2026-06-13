package com.matai.formula.pojo.vo;

import lombok.Data;

/**
 * 设备状态视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class DeviceStatusVo {

    /**
     * 设备名称
     */
    private String name;

    /**
     * 状态：running/maintain/fault/idle
     */
    private String status;

    /**
     * 状态中文描述
     */
    private String statusText;
}
