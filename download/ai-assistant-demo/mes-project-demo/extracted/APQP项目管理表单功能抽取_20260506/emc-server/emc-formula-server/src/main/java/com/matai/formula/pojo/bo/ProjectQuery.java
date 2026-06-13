package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "项目查询对象")
public class ProjectQuery extends BaseQuery {

    @Schema(description = "项目名称（可选，用于筛选）")
    private String projectName;

    @Schema(description = "项目编号（可选，用于筛选）")
    private String projectCode;

    @Schema(description = "产品分类ID（可选，用于筛选）")
    private Long productCategoryId;

    @Schema(description = "客户ID（可选，用于筛选）")
    private Long customerId;

    @Schema(description = "项目状态（可选，用于筛选）")
    private String status;

    @Schema(description = "项目周期筛选-开始月份（格式：yyyy-MM）")
    private String planStartMonth;

    @Schema(description = "项目周期筛选-结束月份（格式：yyyy-MM）")
    private String planEndMonth;

    @Schema(description = "项目类型筛选（客户类/基础研究类）")
    private String projectType;

    @Schema(description = "客户关键字模糊搜索（编号或名称）")
    private String customerKeyword;
}
