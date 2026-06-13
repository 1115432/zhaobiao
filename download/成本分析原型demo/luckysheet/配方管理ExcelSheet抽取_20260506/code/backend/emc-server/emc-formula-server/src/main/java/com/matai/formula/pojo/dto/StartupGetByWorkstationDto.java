package com.matai.formula.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author HuYiBao
 * @date 2025/9/28 16:45
 * @description
 */
@Data
public class StartupGetByWorkstationDto {

    /**
     * 工作台ID
     */
    @NotNull(message = "工作台ID不能为空")
    private Long workstationId;

}
