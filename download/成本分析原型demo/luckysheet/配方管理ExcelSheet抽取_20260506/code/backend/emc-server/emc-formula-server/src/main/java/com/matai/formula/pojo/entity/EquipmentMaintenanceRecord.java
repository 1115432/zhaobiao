package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 设备保养记录实体类
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_equipment_maintenance_record")
public class EquipmentMaintenanceRecord extends BaseEntity {

    /**
     * 设备ID
     */
    @TableField("equipment_id")
    private Long equipmentId;

    /**
     * 保养项目
     */
    @TableField("maintenance_project")
    private String maintenanceProject;

    /**
     * 保养人ID
     */
    @TableField("maintenance_person_id")
    private Long maintenancePersonId;

    /**
     * 保养日期
     */
    @TableField("maintenance_date")
    private LocalDate maintenanceDate;

    /**
     * 保养内容
     */
    @TableField("maintenance_content")
    private String maintenanceContent;
}