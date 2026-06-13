package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * 值日排班实体
 * 映射 emc_duty_schedule 表
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_duty_schedule")
@Accessors(chain = true)
public class DutySchedule extends BaseEntity {

    /**
     * 值日人员ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 值日人员姓名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 值日日期
     */
    @TableField("duty_date")
    private LocalDate dutyDate;

    /**
     * 排班周期类型：daily-每日，weekly-每周
     */
    @TableField("cycle_type")
    private String cycleType;
}
