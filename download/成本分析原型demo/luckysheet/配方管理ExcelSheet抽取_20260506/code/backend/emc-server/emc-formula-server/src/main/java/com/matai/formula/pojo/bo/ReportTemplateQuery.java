package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报告模板查询对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "报告模板查询对象")
public class ReportTemplateQuery extends BaseQuery {

    @Schema(description = "模板名称，支持模糊查询")
    private String templateName;

    @Schema(description = "报告类型，精确匹配")
    private String reportType;

    @Schema(description = "状态：0-草稿 1-已发布 2-已归档")
    private Integer status;
}
