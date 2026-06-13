package com.matai.formula.pojo.dto;

import com.matai.formula.enums.WorkstationTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/9/29 9:30
 * @description
 */
@Data
public class ProcessTaskTodayGetDto {

    /**
     * 工作台类型
     */
    @NotNull(message = "工作台类型不能为空")
    private WorkstationTypeEnum workstationType;

}
