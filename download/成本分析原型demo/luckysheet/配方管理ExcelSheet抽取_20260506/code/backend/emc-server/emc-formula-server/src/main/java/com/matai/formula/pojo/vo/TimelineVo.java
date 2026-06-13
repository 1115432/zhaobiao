package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 时间轴VO
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@Schema(description = "时间轴VO")
public class TimelineVo {

    @Schema(description = "时间")
    private String time;

    @Schema(description = "事件")
    private String event;

    @Schema(description = "操作人")
    private String operator;
}
