package com.matai.formula.pojo.vo;

import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 属性使用记录视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "属性使用记录视图对象")
public class PropertyUsageVo {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 是否必填：0-否，1-是
     */
    @Schema(description = "是否必填：0-否，1-是")
    private Integer isRequire;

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
    @Schema(description = "使用类型")
    private PropertyUseType useType;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private Long createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private Long updateBy;
}