package com.matai.formula.pojo.dto;

import com.matai.formula.enums.WorkstationTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/9/28 16:19
 * @description
 */
@Data
public class StartupCreateDto {

    /**
     * 工作台类型
     */
    @NotNull(message = "工作台类型不能为空")
    private WorkstationTypeEnum workstationType;

    /**
     * 工作台
     */
    @NotNull(message = "工作台ID不能为空")
    private Long workstationId;

}
