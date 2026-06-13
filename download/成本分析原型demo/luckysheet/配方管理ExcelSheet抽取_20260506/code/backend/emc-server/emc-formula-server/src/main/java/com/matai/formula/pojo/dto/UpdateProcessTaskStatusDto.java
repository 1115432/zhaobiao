package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/10/24 14:31
 * @description
 */
@Data
public class UpdateProcessTaskStatusDto {

    /**
     * 单据ID
     */
    @NotNull(message = "生产任务ID不能为空")
    private Long taskId;

    /**
     * 生产任务状态
     */
    @NotNull(message = "生产任务状态不能为空")
    private ProcessTaskStatusEnum status;

}
