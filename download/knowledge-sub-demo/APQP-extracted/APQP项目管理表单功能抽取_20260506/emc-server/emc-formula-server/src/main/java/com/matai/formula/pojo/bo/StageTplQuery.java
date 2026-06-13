package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 阶段主数据查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "阶段主数据查询对象")
public class StageTplQuery extends BaseQuery {

    @Schema(description = "阶段名称（可选，用于筛选）")
    private String stageName;

    @Schema(description = "启用状态（可选，1-启用，0-停用）")
    private Integer enabled;
}
