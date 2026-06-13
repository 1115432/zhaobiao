package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 领取任务请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "领取任务请求参数")
public class TaskClaimDto {

    @Schema(description = "工序任务ID")
    @NotNull(message = "工序任务ID不能为空")
    private Long processTaskId;

    @Schema(description = "当前工位ID")
    @NotNull(message = "工位ID不能为空")
    private Long workstationId;

    @Schema(description = "执行人ID（可选，不传则使用当前登录用户）")
    private Long executorId;
}
