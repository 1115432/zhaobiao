package com.matai.formula.pojo.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.entity.FormulaProportion;
import com.matai.formula.pojo.entity.MaterialProportion;
import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 原料配比
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMappers({
        @AutoMapper(target = MaterialProportion.class),
        @AutoMapper(target = FormulaProportion.class)
})
@Data
@Schema(description = "原料配比对象")
public class MaterialProportionDto {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "原料ID")
    @NotNull(message = "原料ID不能为空")
    private Long materialId;

    @Schema(description = "原料名称")
    private String materialName;

    @Schema(description = "成本")
    private BigDecimal cost;

    @Schema(description = "配比比例（百分比）")
    @NotNull(message = "配比比例不能为空")
    @DecimalMin(value = "0.0000", message = "配比比例必须大于等于0")
    @DecimalMax(value = "100.0000", message = "配比比例不能超过100")
    private BigDecimal proportion;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    @Schema(description = "B/H：1-球磨，2-液体，3-固体")
    private Integer bh;

    @Schema(description = "原料分类")
    private Long categoryId;

    @Schema(description = "原料分类名称")
    private String categoryName;

    @Schema(description = "是否为合并数据")
    private Boolean isMerged;

    @Schema(description = "球磨料编码（仅合并数据有值）")
    private String ballMillMaterialCode;

    @Schema(description = "原料编码")
    private String materialCode;

    @JsonIgnore
    private PsdDto psd;
}
