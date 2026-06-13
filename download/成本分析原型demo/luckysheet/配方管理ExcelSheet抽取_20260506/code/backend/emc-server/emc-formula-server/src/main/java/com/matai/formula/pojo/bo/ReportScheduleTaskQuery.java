package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报告定时任务查询对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "报告定时任务查询对象")
public class ReportScheduleTaskQuery extends BaseQuery {

    @Schema(description = "任务名称，支持模糊查询")
    private String taskName;

    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
