package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告归档查询对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "报告归档查询对象")
public class ReportArchiveQuery extends BaseQuery {

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "关键字（报告名称）")
    private String keyword;

    @Schema(description = "归档时间-开始")
    private LocalDateTime archiveTimeStart;

    @Schema(description = "归档时间-结束")
    private LocalDateTime archiveTimeEnd;
}
