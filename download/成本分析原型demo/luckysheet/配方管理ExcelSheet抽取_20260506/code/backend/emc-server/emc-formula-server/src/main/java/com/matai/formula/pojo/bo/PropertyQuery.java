package com.matai.formula.pojo.bo;

import com.matai.formula.enums.PropertyType;
import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 属性查询对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "属性查询对象")
public class PropertyQuery extends BaseQuery {

    /**
     * 属性名称（模糊查询）
     */
    @Schema(description = "属性名称")
    private String propertyName;

    /**
     * 属性类型：1-数值，2-单行文本
     */
    @Schema(description = "属性类型：1-数值，2-单行文本")
    private PropertyType propertyType;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @Schema(description = "使用类型：1-通用属性，2-原料类型，3-中间体类型")
    private PropertyUseType useType;

    /**
     * 单位
     */
    @Schema(description = "单位")
    private String unit;
}