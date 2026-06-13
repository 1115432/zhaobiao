package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备保养记录视图对象
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@Schema(description = "设备保养记录视图对象")
public class EquipmentMaintenanceRecordVo {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Long equipmentId;

    /**
     * 保养项目
     */
    @Schema(description = "保养项目")
    private String maintenanceProject;

    /**
     * 保养人ID
     */
    @Schema(description = "保养人ID")
    private Long maintenancePersonId;

    /**
     * 保养人姓名
     */
    @Schema(description = "保养人姓名")
    private String maintenancePersonName;

    /**
     * 保养日期
     */
    @Schema(description = "保养日期")
    private LocalDate maintenanceDate;

    /**
     * 保养内容
     */
    @Schema(description = "保养内容")
    private String maintenanceContent;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    @Schema(description = "创建人ID")
    private Long createBy;

    /**
     * 更新人ID
     */
    @Schema(description = "更新人ID")
    private Long updateBy;
}