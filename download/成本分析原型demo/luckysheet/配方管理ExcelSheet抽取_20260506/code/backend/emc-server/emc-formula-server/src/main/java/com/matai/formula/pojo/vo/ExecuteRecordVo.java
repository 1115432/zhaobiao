package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 执行记录VO
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@Schema(description = "执行记录VO")
public class ExecuteRecordVo {

    @Schema(description = "工序名称")
    private String processName;

    @Schema(description = "执行人")
    private String executorName;

    @Schema(description = "工作台")
    private String workstation;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "完成时间")
    private String completeTime;

    @Schema(description = "耗时")
    private String duration;

    @Schema(description = "执行数据JSON")
    private String executeData;
}
