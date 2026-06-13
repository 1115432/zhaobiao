package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.CakeDelivery;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 打饼发货列表VO
 *
 * @author AI
 * @date 2026-02-24
 */
@AutoMapper(target = CakeDelivery.class)
@Data
public class CakeDeliveryListVo {

    private Long id;
    private Long requirementId;
    private String reqCode;
    private Integer reqType;
    private String materialType;
    private String model;
    private BigDecimal targetWeight;
    private BigDecimal actualWeight;
    private String customerName;
    private String contact;
    private String transportMethod;
    private Integer isUrgent;
    private Integer deliveryStatus;
    private Integer scanResult;
    private LocalDateTime createTime;
}
