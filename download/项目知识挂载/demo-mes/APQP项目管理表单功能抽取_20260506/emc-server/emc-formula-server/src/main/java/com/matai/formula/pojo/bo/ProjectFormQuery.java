package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目表单实例查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "项目表单实例查询对象")
public class ProjectFormQuery extends BaseQuery {

    @Schema(description = "项目ID（必填）")
    private Long projectId;

    @Schema(description = "项目阶段实例ID（可选，用于筛选）")
    private Long projectStageId;

    @Schema(description = "表单状态（可选，用于筛选）")
    private String status;
}
