package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.IntermediateCategory;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 中间体分类列表VO
 *
 * @author Matai
 * @date 2025-09-02
 */
@AutoMapper(target = IntermediateCategory.class)
@Data
@Schema(name = "IntermediateCategoryListVo", description = "中间体分类列表对象")
public class IntermediateCategoryListVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "类型代号（由类型名称前两字拼音首字母动态解析，非表字段）")
    private String letterCode;

    @Schema(description = "原料引用次数")
    private Integer materialReferCount = 0;

    @Schema(description = "中间体数量")
    private Integer intermediateCount = 0;

    @Schema(description = "中间体性能属性列表")
    private List<PropertyVo> propertyList;

    @Schema(description = "粒度数据开关：0-关闭，1-开启")
    private Integer enableGranularityData;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}