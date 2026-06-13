package com.matai.formula.pojo.bo;

import com.matai.formula.enums.EquipmentStatusEnum;
import com.matai.formula.enums.EquipmentTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备查询对象
 *
 * @author Matai
 * @date 2025-09-03
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "设备查询对象")
public class EquipmentQuery extends BaseQuery {

    /**
     * 设备名称（模糊查询）
     */
    @Schema(description = "设备名称（模糊查询）")
    private String equipmentName;

    /**
     * 设备编号（模糊查询）
     */
    @Schema(description = "设备编号（模糊查询）")
    private String equipmentCode;

    /**
     * 设备类型（完全匹配，通过code值）
     */
    @Schema(description = "设备类型（完全匹配）")
    private EquipmentTypeEnum equipmentType;

    /**
     * 设备状态（完全匹配，通过code值）
     */
    @Schema(description = "设备状态（完全匹配）")
    private EquipmentStatusEnum equipmentStatus;

    /**
     * 所属工作台ID
     */
    @Schema(description = "所属工作台ID")
    private Long workstationId;

    /**
     * 所属部门ID
     */
    @Schema(description = "所属部门ID")
    private Long departmentId;

    /**
     * 设备管理员ID
     */
    @Schema(description = "设备管理员ID")
    private Long equipmentManagerId;

    /**
     * 设备负责人ID
     */
    @Schema(description = "设备负责人ID")
    private Long equipmentResponsibleId;
}