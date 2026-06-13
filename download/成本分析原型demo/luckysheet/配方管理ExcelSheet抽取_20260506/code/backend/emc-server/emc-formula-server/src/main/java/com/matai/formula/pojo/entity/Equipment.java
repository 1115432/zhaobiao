package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.EquipmentStatusEnum;
import com.matai.formula.enums.EquipmentTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备信息实体类
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_equipment")
public class Equipment extends BaseEntity {

    /**
     * 设备名称
     */
    @TableField("equipment_name")
    private String equipmentName;

    /**
     * 设备编号
     */
    @TableField("equipment_code")
    private String equipmentCode;

    /**
     * 设备类型：1-称重，2-球磨，3-高搅，4-分散，5-挤出，6-离心，7-后混，8-磁选，9-中间体生产，10-检测压机
     */
    @TableField("equipment_type")
    private EquipmentTypeEnum equipmentType;

    /**
     * 设备状态：1-正常使用，2-保养中，3-维修中，4-故障待修，5-停用，6-已报废
     */
    @TableField("equipment_status")
    private EquipmentStatusEnum equipmentStatus;

    /**
     * 所属工作台ID
     */
    @TableField("workstation_id")
    private Long workstationId;

    /**
     * 所属部门ID
     */
    @TableField("department_id")
    private Long departmentId;

    /**
     * 设备管理员ID
     */
    @TableField("equipment_manager_id")
    private Long equipmentManagerId;

    /**
     * 设备负责人ID
     */
    @TableField("equipment_responsible_id")
    private Long equipmentResponsibleId;

    /**
     * 其他信息（JSON格式字符串）
     */
    @TableField("json")
    private String extraInfo;
}