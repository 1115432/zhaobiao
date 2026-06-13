package com.matai.formula.pojo.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 设备保养记录业务对象
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@Schema(description = "设备保养记录业务对象")
public class EquipmentMaintenanceRecordBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 设备ID
     */
    @Schema(description = "设备ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long equipmentId;

    /**
     * 保养项目
     */
    @Schema(description = "保养项目", requiredMode = Schema.RequiredMode.REQUIRED)
    private String maintenanceProject;

    /**
     * 保养人ID
     */
    @Schema(description = "保养人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long maintenancePersonId;

    /**
     * 保养日期
     */
    @Schema(description = "保养日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone="GMT+8")
    private LocalDate maintenanceDate;

    /**
     * 保养内容
     */
    @Schema(description = "保养内容")
    private String maintenanceContent;
}