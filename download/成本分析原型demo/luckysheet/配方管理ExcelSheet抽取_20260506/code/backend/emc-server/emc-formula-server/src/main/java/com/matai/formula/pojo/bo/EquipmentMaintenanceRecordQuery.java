package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备保养记录查询对象
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "设备保养记录查询对象")
public class EquipmentMaintenanceRecordQuery extends BaseQuery {

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Long equipmentId;

}