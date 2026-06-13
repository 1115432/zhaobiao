package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/9/28 16:45
 * @description
 */
@Data
public class WorkstationGetByProcessTaskTypeDto {

    /**
     * 工序任务类型
     */
    @NotNull(message = "工序任务类型不能为空")
    private ProcessTaskTypeEnum taskType;

}
