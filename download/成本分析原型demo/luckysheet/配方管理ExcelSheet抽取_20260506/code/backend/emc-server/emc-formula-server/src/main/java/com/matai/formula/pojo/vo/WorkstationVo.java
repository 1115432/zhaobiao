package com.matai.formula.pojo.vo;

import com.matai.formula.enums.WorkstationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作台视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "工作台视图对象")
public class WorkstationVo {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 工作台名称
     */
    @Schema(description = "工作台名称")
    private String workstationName;

    /**
     * 工作台类型
     */
    @Schema(description = "工作台类型")
    private WorkstationTypeEnum workstationType;

    /**
     * IP地址
     */
    @Schema(description = "IP地址")
    private String ipAddress;

    /**
     * 包含的设备列表
     */
    @Schema(description = "包含的设备列表")
    private List<String> equipmentNameList;

    /**
     * 关联设备数
     */
    @Schema(description = "关联设备数")
    private Integer equipmentCount;

    /**
     * 关联任务数
     */
    @Schema(description = "关联任务数")
    private Integer taskCount;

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
     * 创建人
     */
    @Schema(description = "创建人")
    private Long createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private Long updateBy;
}