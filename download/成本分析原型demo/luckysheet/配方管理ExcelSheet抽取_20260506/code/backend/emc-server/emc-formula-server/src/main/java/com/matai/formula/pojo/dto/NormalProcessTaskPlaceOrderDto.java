package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskTypeEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * @author HuYiBao
 * @date 2025/10/10 10:04
 * @description
 */
@Data
public class NormalProcessTaskPlaceOrderDto {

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
     * 工序任务类型
     */
    @NotNull(message = "工序任务类型不能为空")
    private ProcessTaskTypeEnum taskType;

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
     * 排序
     */
    @NotNull(message = "排序不能为空")
    @Min(value = 1, message = "排序不能小于1")
    private Integer order;

    /**
     * 扩展信息JSON
     */
    private Map<String, Object> extractInfo;

}
