package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author HuYiBao
 * @data 2025/9/19 14:28
 * @description
 */
@Data
public class CreateBallMillCodeDto {

    @Data
    public static class MaterialDto {

        @Schema(description = "原料ID")
        private Long materialId;

        @Schema(description = "原料名称")
        private String materialName;

        @Schema(description = "原料编码")
        private String materialCode;

        @Schema(description = "配比比例（百分比）")
        @NotNull(message = "配比比例不能为空")
        @DecimalMin(value = "0.0000", message = "配比比例必须大于等于0")
        @DecimalMax(value = "100.0000", message = "配比比例不能超过100")
        private BigDecimal proportion;

        @Schema(description = "B/H：1-球磨，2-液体，3-固体")
        private Integer bh;

        @Schema(description = "B/H：1-球磨，2-液体，3-固体")
        private Integer newBh;

        @Schema(description = "原料分类")
        private Long categoryId;

        @Schema(description = "原料分类名称")
        private String categoryName;

    }

    @Schema(description = "配方ID")
    private Long id;

    @Schema(description = "原料检查列表")
    private List<MaterialDto> materials;

}
