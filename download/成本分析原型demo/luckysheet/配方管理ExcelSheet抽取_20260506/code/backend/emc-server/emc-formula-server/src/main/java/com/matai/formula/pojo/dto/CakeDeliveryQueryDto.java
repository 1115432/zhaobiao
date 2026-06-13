package com.matai.formula.pojo.dto;

import com.matai.core.domain.PageParam;
import lombok.Data;

/**
 * 打饼发货查询DTO
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
public class CakeDeliveryQueryDto {

    /** 发货状态 */
    private Integer deliveryStatus;

    /** 分页参数 */
    private PageParam pageParam = new PageParam();
}
