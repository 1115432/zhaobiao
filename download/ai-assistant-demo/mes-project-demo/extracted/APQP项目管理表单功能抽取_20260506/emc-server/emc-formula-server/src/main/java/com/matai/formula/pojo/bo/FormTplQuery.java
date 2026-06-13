package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 表单模板查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "表单模板查询对象")
public class FormTplQuery extends BaseQuery {

    @Schema(description = "表单名称（可选，用于筛选）")
    private String formName;

    @Schema(description = "文件编号（可选，用于筛选）")
    private String fileCode;

    @Schema(description = "页面标识（可选，用于筛选）")
    private String pageKey;

    @Schema(description = "启用状态（可选，1-启用，0-停用）")
    private Integer enabled;
}
