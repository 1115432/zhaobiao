package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 阶段-表单-分类矩阵列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "阶段-表单-分类矩阵列表视图对象")
public class StageFormMatrixListVo {

    @Schema(description = "矩阵ID")
    private Long id;

    @Schema(description = "产品分类ID")
    private Long productCategoryId;

    @Schema(description = "产品分类名称")
    private String productCategoryName;

    @Schema(description = "阶段模板ID")
    private Long stageTplId;

    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "表单模板ID")
    private Long formTplId;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "文件编号")
    private String fileCode;

    @Schema(description = "是否适用（1-适用，0-不适用）")
    private Integer applicable;

    @Schema(description = "是否必填（1-必填，0-非必填）")
    private Integer required;

    @Schema(description = "默认责任角色")
    private String defaultRole;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
