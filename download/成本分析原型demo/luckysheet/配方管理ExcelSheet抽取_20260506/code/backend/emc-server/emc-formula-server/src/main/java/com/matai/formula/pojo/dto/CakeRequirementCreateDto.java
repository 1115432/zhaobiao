package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建打饼需求DTO
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
public class CakeRequirementCreateDto {

    @NotNull(message = "需求类型不能为空")
    private Integer reqType;

    @NotBlank(message = "饼料种类不能为空")
    @Size(max = 30, message = "饼料种类长度不能超过30")
    private String materialType;

    @NotBlank(message = "规格型号不能为空")
    @Size(max = 30, message = "规格型号长度不能超过30")
    private String model;

    @NotNull(message = "目标重量不能为空")
    private BigDecimal targetWeight;

    @Size(max = 15, message = "封装器件长度不能超过15")
    private String packageType;

    @Size(max = 150, message = "包装要求长度不能超过150")
    private String packagingReq;

    @Size(max = 30, message = "客户名称长度不能超过30")
    private String customerName;

    @Size(max = 30, message = "联系方式长度不能超过30")
    private String contact;

    @Size(max = 10, message = "运输方式长度不能超过10")
    private String transportMethod;

    private Integer isUrgent;
}
