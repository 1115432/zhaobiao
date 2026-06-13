package com.matai.formula.pojo.bo;

import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 属性使用记录查询对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "属性使用记录查询对象")
public class PropertyUsageQuery extends BaseQuery {

    /**
     * 属性ID，关联property表
     */
    @Schema(description = "属性ID")
    private Long propertyId;

    /**
     * 数据ID，关联具体业务数据
     */
    @Schema(description = "数据ID")
    private Long dataId;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @Schema(description = "使用类型：1-通用属性，2-原料类型，3-中间体类型")
    private PropertyUseType useType;
}