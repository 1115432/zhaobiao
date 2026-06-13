package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询配方对象
 *
 * @author Matai
 * @date 2025-08-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询配方请求对象")
public class FormulaQuery extends BaseQuery {

    @Schema(description = "配方名称")
    private String formulaName;

    @Schema(description = "配方型号")
    private String formulaCode;

    @Schema(description = "配方版本号")
    private String formulaVersion;

    @Schema(description = "基础配方ID")
    private Long baseFormulaId;

    @Schema(description = "状态：0-草稿，1-发布，2-禁用")
    private Integer status;

    @Schema(description = "创建人ID，用于按创建人筛选配方")
    private Long createBy;
}
