package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工况简报分页查询参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工况简报查询对象")
@Accessors(chain = true)
public class WorkConditionReportQuery extends BaseQuery {

    @Schema(description = "简报编码（模糊查询）")
    private String reportCode;

    @Schema(description = "统计开始时间起")
    private LocalDateTime startTimeFrom;

    @Schema(description = "统计开始时间止")
    private LocalDateTime startTimeTo;
}
