package com.matai.formula.pojo.bo;

import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 属性使用记录业务对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "属性使用记录业务对象")
public class PropertyUsageBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 属性ID，关联property表
     */
    @Schema(description = "属性ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long propertyId;

    /**
     * 数据ID，关联具体业务数据
     */
    @Schema(description = "数据ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long dataId;

    /**
     * 使用类型：1-通用属性，2-原料类型，3-中间体类型
     */
    @Schema(description = "使用类型：1-通用属性，2-原料类型，3-中间体类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private PropertyUseType useType;

    /**
     * 是否必填：0-否，1-是
     */
    @Schema(description = "是否必填：0-否，1-是")
    private Integer isRequire;
}