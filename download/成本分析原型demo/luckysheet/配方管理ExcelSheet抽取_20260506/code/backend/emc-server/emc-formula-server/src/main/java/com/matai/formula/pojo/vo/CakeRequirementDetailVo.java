package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.CakeRequirement;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 打饼需求详情VO
 *
 * @author AI
 * @date 2026-02-24
 */
@AutoMapper(target = CakeRequirement.class)
@Data
public class CakeRequirementDetailVo {

    private Long id;
    private String reqCode;
    private Integer reqType;
    private String materialType;
    private String model;
    private BigDecimal targetWeight;
    private String packageType;
    private String packagingReq;
    private String customerName;
    private String contact;
    private String transportMethod;
    private Integer status;
    private Integer isUrgent;
    private Long processTaskId;
    private BigDecimal actualWeight;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
