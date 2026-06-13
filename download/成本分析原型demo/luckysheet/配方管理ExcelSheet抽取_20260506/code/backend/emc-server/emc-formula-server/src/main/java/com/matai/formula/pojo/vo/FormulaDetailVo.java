package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Formula;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配方详情VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Formula.class)
@Data
@Schema(name = "FormulaDetailVo", description = "配方详情对象")
public class FormulaDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "配方名称")
    private String formulaName;

    @Schema(description = "配方型号")
    private String formulaCode;

    @Schema(description = "配方版本号")
    private String formulaVersion;

    @Schema(description = "基础配方ID，用于配方迭代")
    private Long baseFormulaId;

    @Schema(description = "状态：0-草稿，1-发布，2-禁用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "更新人")
    private Long updateBy;

    @JsonIgnore
    private String json;

    @Schema(description = "粒度数据信息")
    private PsdDto psd;

    @Schema(description = "配方")
    private List<MaterialProportionDto> proportions;

    @Schema(description = "配方描述")
    private String description;

    @Schema(description = "配方备注（汇总区域备注行）")
    private String formulaRemark;
}
