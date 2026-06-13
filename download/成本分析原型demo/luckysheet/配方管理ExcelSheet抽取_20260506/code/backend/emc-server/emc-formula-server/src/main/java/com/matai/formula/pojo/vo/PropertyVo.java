package com.matai.formula.pojo.vo;

import com.matai.formula.enums.PropertyType;
import com.matai.formula.enums.PropertyUseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 属性视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "属性视图对象")
public class PropertyVo {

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
     * 属性名称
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
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 使用记录：原料列表
     */
    @Schema(description = "使用记录：原料列表")
    private List<String> materialNameList = new ArrayList<>();

    /**
     * 使用记录：中间体列表
     */
    @Schema(description = "使用记录：中间体列表")
    private List<String> middleBodyNameList = new ArrayList<>();

}