package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.MaterialCategory;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 原料分类列表VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = MaterialCategory.class)
@Data
@Schema(name = "MaterialCategoryListVo", description = "原料分类列表对象")
public class MaterialCategoryListVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类代码")
    private String code;

    @Schema(description = "系统内置：0-否，1-是")
    private Boolean system;

    @Schema(description = "原料性能属性列表")
    private List<PropertyVo> propertyList;

    @Schema(description = "粒度数据开关：0-关闭，1-开启")
    private Integer enableGranularityData;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "原料引用次数")
    private Integer materialReferCount = 0;

    @Schema(description = "类型标识：1-原料类型，2-中间体类型")
    private Integer useType;
}
