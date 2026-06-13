package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Material;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 原料详情VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Material.class)
@Data
@Schema(name = "MaterialDetailVo", description = "原料详情对象")
public class MaterialDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "原料名称（中间体场景即中间体原料代码）")
    private String materialName;

    @Schema(description = "原料编码")
    private String materialCode;

    @Schema(description = "原料类型：1-原材料，2-中间体")
    private Integer materialType;

    @Schema(description = "成本")
    private BigDecimal cost;

    @Schema(description = "B/H：1-球磨，2-液体，3-固体")
    private Integer bh;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态：0-草稿，1-启用，2-禁用")
    private Integer status;

    @JsonIgnore
    private String json;

    @Schema(description = "过筛目数称量精度")
    private String weighingAccuracy;

    @Schema(description = "粒度数据")
    private PsdDto psd;

    @Schema(description = "配方，仅中间体需要")
    private List<MaterialProportionDto> proportions;

    @Schema(description = "自定义提交信息：json对象{}")
    private Map<String, Object> extractInfo;

    @Schema(description = "是否存在中间体下单记录（有则不可修改原料代码）")
    private Boolean hasIntermediateOrder;
}
