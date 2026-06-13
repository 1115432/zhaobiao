package com.matai.formula.pojo.bo;

import com.matai.formula.enums.PropertyType;
import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 属性业务对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "属性业务对象")
public class PropertyBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 属性名称
     */
    @Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 50, message = "属性名称不能超过50个字符")
    private String propertyName;

    /**
     * 属性类型：1-数值，2-单行文本
     */
    @Schema(description = "属性类型：1-数值，2-单行文本", requiredMode = Schema.RequiredMode.REQUIRED)
    private PropertyType propertyType;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @Schema(description = "使用类型：1-通用属性，2-原料类型，3-中间体类型")
    private PropertyUseType useType = PropertyUseType.GENERAL;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @Size(max = 20, message = "单位不能超过20个字符")
    private String unit;
}