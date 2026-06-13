package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * @author HuYiBao
 * @date 2025/9/28 17:07
 * @description
 */
@Data
public class ProcessTaskPlaceOrderDto {

    /**
     * 工序任务ID
     */
    @NotNull(message = "工序任务ID不能为空")
    private Long processTaskId;

    /**
     * 下单人ID
     */
    @NotNull(message = "下单人ID不能为空")
    private Long ordererId;

    /**
     * 执行人ID
     */
    private Long executorId;

    /**
     * 工作台ID
     */
    @NotNull(message = "工作台ID不能为空")
    private Long workstationId;

    /**
     * 开机顺序ID
     */
    @NotNull(message = "开机顺序ID不能为空")
    private Long startupId;

    /**
     * 扩展信息JSON
     */
    private Map<String, Object> extractInfo;

}
