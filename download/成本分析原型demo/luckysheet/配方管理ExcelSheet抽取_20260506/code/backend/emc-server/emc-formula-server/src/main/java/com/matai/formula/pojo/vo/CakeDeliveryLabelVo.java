package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.CakeDelivery;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 打饼外包装标签VO
 *
 * @author AI
 * @date 2026-02-24
 */
@AutoMapper(target = CakeDelivery.class)
@Data
public class CakeDeliveryLabelVo {

    private Long deliveryId;
    private Long requirementId;
    private String reqCode;
    private String materialType;
    private String model;
    private BigDecimal targetWeight;
    private BigDecimal actualWeight;
    private String packageType;
    private String customerName;
    private String contact;
    private String transportMethod;
}
