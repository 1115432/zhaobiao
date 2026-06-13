package com.matai.formula.pojo.bo;

import com.matai.formula.pojo.entity.MaterialCategory;
import com.matai.formula.pojo.vo.PropertyVo;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 更新中间体性能属性BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = MaterialCategory.class)
@Data
@Schema(description = "更新中间体性能属性请求对象")
public class IntermediateCategoryPropertyBo {

    @Schema(description = "中间体性能属性列表")
    private List<PropertyVo> propertyList;

    @Schema(description = "粒度数据开关：0-关闭，1-开启")
    private Integer enableGranularityData;

}
