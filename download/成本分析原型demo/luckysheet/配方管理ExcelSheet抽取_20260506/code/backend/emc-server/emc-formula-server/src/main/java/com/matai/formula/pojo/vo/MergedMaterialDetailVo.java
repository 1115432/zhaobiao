package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.dto.MaterialProportionDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 合并后的原料明细响应VO
 *
 * @author Matai
 * @date 2025-01-20
 */
@Data
@Schema(description = "合并后的原料明细")
public class MergedMaterialDetailVo {

    @Schema(description = "高搅单原料明细")
    private List<MaterialProportionDto> highMixingMaterialDetails;

    @Schema(description = "球磨单原料明细")
    private List<MaterialProportionDto> ballMillMaterialDetails;
}