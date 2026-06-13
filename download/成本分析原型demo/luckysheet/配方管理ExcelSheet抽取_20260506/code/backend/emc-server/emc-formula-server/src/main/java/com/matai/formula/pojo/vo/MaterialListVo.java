package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.dto.PsdDataDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Material;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 原料列表VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Material.class)
@Data
@Schema(name = "MaterialListVo", description = "原料列表对象")
public class MaterialListVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "原料名称")
    private String materialName;

    @Schema(description = "原料编码")
    private String materialCode;

    @Schema(description = "原料类型：1-原材料，2-中间体")
    private Integer materialType;

    @Schema(description = "成本")
    private BigDecimal cost;

    @Schema(description = "B/H：1-球磨，2-液体，3-固体")
    private Integer bh;

    @Schema(description = "B/H名称")
    private String bhName;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "配比比例（百分比）")
    private BigDecimal proportion;

    @Schema(description = "状态：0-草稿，1-启用，2-禁用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @JsonIgnore
    private String json;

    @Schema(description = "生产任务数量/下达任务数量")
    private Long orderTaskCount;

    @Schema(description = "粒度数据")
    private PsdDto psd;

    @Schema(description = "显示字段数据")
    private List<PsdDataDto> titleDatas;

    @Schema(description = "自定义提交信息：json对象{}")
    private Map<String, Object> extractInfo;
}
