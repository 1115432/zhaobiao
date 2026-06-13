package com.matai.formula.pojo.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.entity.BallMillMaterial;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 球磨料DTO
 *
 * @author Matai
 * @date 2025-01-20
 */
@AutoMapper(target = BallMillMaterial.class)
@Data
@Schema(description = "球磨料对象")
public class BallMillMaterialDto {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "球磨料编码")
    private String materialCode;

    @Schema(description = "首次生产时间")
    private LocalDateTime firstProductionTime;

    @Schema(description = "累计生产总量(kg)")
    private BigDecimal totalProduction;

    @Schema(description = "原料信息MD5")
    private String rawMaterialsMd5;

    @JsonIgnore
    private String json;

    @Schema(description = "原料信息列表")
    private List<MaterialProportionDto> rawMaterials;
}