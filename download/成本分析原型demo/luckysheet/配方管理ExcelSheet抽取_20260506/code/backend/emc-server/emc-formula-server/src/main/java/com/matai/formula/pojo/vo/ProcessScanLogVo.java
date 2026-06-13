package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 扫描记录视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "扫描记录视图对象")
public class ProcessScanLogVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "工序任务ID")
    private Long processTaskId;

    @Schema(description = "工序任务名称")
    private String processTaskName;

    @Schema(description = "扫描工位ID")
    private Long workstationId;

    @Schema(description = "工位名称")
    private String workstationName;

    @Schema(description = "扫描人ID")
    private Long scanBy;

    @Schema(description = "扫描时间")
    private LocalDateTime scanTime;

    @Schema(description = "扫描内容")
    private String scanContent;

    @Schema(description = "扫描结果：1-成功，2-失败")
    private Integer scanResult;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "工序单编号")
    private String orderCode;

    @Schema(description = "工序类型名称")
    private String processTypeName;

    @Schema(description = "扫描人姓名")
    private String scanByName;
}
