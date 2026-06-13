package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告实例查询对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "报告实例查询对象")
public class ReportInstanceQuery extends BaseQuery {

    @Schema(description = "模板ID，精确匹配")
    private Long templateId;

    @Schema(description = "状态：0-生成中 1-待审核 2-已完成 3-已失败")
    private Integer status;

    @Schema(description = "生成时间范围-开始")
    private LocalDateTime generateTimeStart;

    @Schema(description = "生成时间范围-结束")
    private LocalDateTime generateTimeEnd;

    @Schema(description = "报告名称，支持模糊查询")
    private String reportName;
}
