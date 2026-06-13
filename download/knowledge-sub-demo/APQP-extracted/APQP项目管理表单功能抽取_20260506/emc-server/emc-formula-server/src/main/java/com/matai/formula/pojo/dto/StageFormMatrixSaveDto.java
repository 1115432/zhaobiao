package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 阶段-表单-分类矩阵保存数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "阶段-表单-分类矩阵保存数据传输对象")
public class StageFormMatrixSaveDto {

    @Schema(description = "矩阵ID（新增时为空，编辑时必填）")
    private Long id;

    @NotNull(message = "产品分类ID不能为空")
    @Schema(description = "产品分类ID")
    private Long productCategoryId;

    @NotNull(message = "阶段模板ID不能为空")
    @Schema(description = "阶段模板ID")
    private Long stageTplId;

    @NotNull(message = "表单模板ID不能为空")
    @Schema(description = "表单模板ID")
    private Long formTplId;

    @Schema(description = "是否适用（1-适用，0-不适用，默认1）")
    private Integer applicable;

    @Schema(description = "是否必填（1-必填，0-非必填，默认0）")
    private Integer required;

    @Size(max = 100, message = "默认责任角色最大长度为100字符")
    @Schema(description = "默认责任角色")
    private String defaultRole;

    @Size(max = 500, message = "备注最大长度为500字符")
    @Schema(description = "备注")
    private String remark;
}
