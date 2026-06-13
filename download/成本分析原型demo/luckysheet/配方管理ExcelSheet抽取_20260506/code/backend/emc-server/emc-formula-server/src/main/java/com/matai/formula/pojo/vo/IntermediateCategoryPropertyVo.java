package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 中间体性能属性VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@Schema(description = "中间体性能属性VO")
public class IntermediateCategoryPropertyVo {

    @Schema(description = "中间体性能属性列表")
    private List<PropertyVo> propertyList;

    @Schema(description = "粒度数据开关：0-关闭，1-开启")
    private Integer enableGranularityData;

}
