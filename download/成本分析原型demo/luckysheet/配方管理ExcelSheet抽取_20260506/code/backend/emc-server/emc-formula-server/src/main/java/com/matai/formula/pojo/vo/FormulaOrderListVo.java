package com.matai.formula.pojo.vo;

import com.matai.formula.enums.FormulaOrderStatusEnum;
import com.matai.formula.pojo.entity.FormulaOrder;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 配方检查下单列表VO
 *
 * @author HuYiBao
 * @date 2025-08-19
 */
@AutoMapper(target = FormulaOrder.class)
@Data
@Schema(description = "配方检查下单列表响应对象")
public class FormulaOrderListVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "创建人ID")
    private Long createBy;

    @Schema(description = "创建人姓名")
    private String createByName;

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

    @Schema(description = "生产状态")
    private FormulaOrderStatusEnum status;

    @Schema(description = "生产状态文本")
    private String statusText;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "JSON数据", example = "{\"totalProduction\":\"1000kg\",\"maxBagWeight\":\"25kg\",\"cleaningRequirement\":\"标准清洗\",\"referenceBatchNo\":\"REF-001\",\"processUsage\":\"注塑成型\",\"followUpTest\":true,\"ballMillRequiredWeight\":\"500kg\",\"ballMillTotalWeight\":...")
    private Map<String, Object> orderData;
}