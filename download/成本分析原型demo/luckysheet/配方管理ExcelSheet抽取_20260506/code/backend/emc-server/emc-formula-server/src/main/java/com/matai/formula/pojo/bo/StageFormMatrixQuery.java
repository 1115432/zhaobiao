package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 阶段-表单-分类矩阵查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "阶段-表单-分类矩阵查询对象")
public class StageFormMatrixQuery extends BaseQuery {

    @Schema(description = "产品分类ID（可选，用于筛选）")
    private Long productCategoryId;

    @Schema(description = "阶段模板ID（可选，用于筛选）")
    private Long stageTplId;

    @Schema(description = "表单模板ID（可选，用于筛选）")
    private Long formTplId;
}
