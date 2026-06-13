package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采集记录视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "采集记录视图对象")
public class DeviceCollectRecordVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "设备ID")
    private Long equipmentId;

    @Schema(description = "设备名称")
    private String equipmentName;

    @Schema(description = "关联工序任务ID")
    private Long processTaskId;

    @Schema(description = "采集时间")
    private LocalDateTime collectTime;

    @Schema(description = "采集数据JSON")
    private String collectData;

    @Schema(description = "是否被人工修正")
    private Integer isModified;

    @Schema(description = "修正原因")
    private String modifyReason;
}
