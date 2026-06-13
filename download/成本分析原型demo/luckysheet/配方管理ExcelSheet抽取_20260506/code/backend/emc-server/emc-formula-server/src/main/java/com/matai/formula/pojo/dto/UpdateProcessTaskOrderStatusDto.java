package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskOrderType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/9/29 9:19
 * @description
 */
@Data
public class UpdateProcessTaskOrderStatusDto {

    /**
     * 单据ID
     */
    @NotNull(message = "单据ID不能为空")
    private Long orderId;

    /**
     * 单据类型
     */
    @NotNull(message = "单据类型不能为空")
    private ProcessTaskOrderType orderType;

}
