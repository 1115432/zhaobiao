package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 配方检查下单详情VO
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@Data
@Schema(description = "配方检查下单详情响应对象")
public class FormulaOrderDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "配方ID")
    private Long formulaId;

    @Schema(description = "配方名称")
    private String formulaName;

    @Schema(description = "批号")
    private String batchNo;

    @Schema(description = "最大颗粒度")
    private String maxParticleSize;

    @Schema(description = "发单人ID")
    private Long issuerId;

    @Schema(description = "发单人姓名")
    private String issuerName;

    @Schema(description = "球磨料编码")
    private String ballMillMaterialCode;

    @Schema(description = "球磨单批号")
    private String ballMillBatchNo;

    @Schema(description = "生产产线")
    private String productionLine;

    @Schema(description = "是否试验料")
    private Boolean isTestMaterial;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "JSON数据", example = "{\"totalProduction\":\"1000kg\",\"maxBagWeight\":\"25kg\",\"cleaningRequirement\":\"标准清洗\",\"referenceBatchNo\":\"REF-001\",\"processUsage\":\"注塑成型\",\"followUpTest\":true,\"ballMillRequiredWeight\":\"500kg\",\"ballMillTotalWeight\":\"600kg\",\"highMixMaterials\":[{\"materialCode\":\"PVC001\",\"materialName\":\"PVC树脂\",\"requiredWeight\":\"400kg\"}],\"ballMillMaterials\":[{\"materialCode\":\"CaCO3001\",\"materialName\":\"碳酸钙\",\"requiredWeight\":\"200kg\"}],\"ballMillConfig\":{\"ballMillTime\":\"2\",\"ballMillSpeed\":\"300\"},\"highMixConfig\":{\"liquidMixTime\":\"30\"},\"disperserConfig\":{\"needDispersion\":true},\"postMixConfig\":{\"postMixTime\":\"10\"},\"magneticSeparationConfig\":{\"magneticSeparationTime\":\"5\"},\"couplingAgentConfig\":{\"addingMethod\":\"喷雾\"},\"extrusionConfig\":{\"zone2Temperature\":\"180\"},\"centrifugalConfig\":{\"centrifugalSpeed\":\"3000\"}}")
    private Map<String, Object> orderData;


}