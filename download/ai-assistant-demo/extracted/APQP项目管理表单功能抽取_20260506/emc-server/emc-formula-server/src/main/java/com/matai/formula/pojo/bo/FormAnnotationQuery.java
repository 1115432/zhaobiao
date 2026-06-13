package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 表单批注查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "表单批注查询对象")
public class FormAnnotationQuery extends BaseQuery {

    @Schema(description = "表单模板ID（必填）")
    private Long formTplId;

    @Schema(description = "锚点Key（可选，用于筛选）")
    private String anchorKey;
}
