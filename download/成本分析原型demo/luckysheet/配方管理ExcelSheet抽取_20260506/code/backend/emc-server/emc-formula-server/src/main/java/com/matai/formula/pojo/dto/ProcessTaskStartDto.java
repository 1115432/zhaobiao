package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 生产任务启动DTO
 *
 * @author AI Assistant
 * @date 2025/10/27
 * @description 生产任务启动参数
 */
@Data
@Schema(description = "生产任务启动参数")
public class ProcessTaskStartDto {

    /**
     * 工序任务ID
     */
    @NotNull(message = "工序任务ID不能为空")
    @Schema(description = "工序任务ID", required = true)
    private Long processTaskId;

    /**
     * 执行人ID
     */
    @NotNull(message = "执行人ID不能为空")
    @Schema(description = "执行人ID", required = true)
    private Long executorId;
}
