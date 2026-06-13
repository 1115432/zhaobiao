package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 生产任务暂存DTO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 生产任务暂存参数，用于保存任务数据但不改变任务状态
 */
@Data
@Schema(description = "生产任务暂存参数")
public class ExecutableProcessTaskSaveDto {

    /**
     * 工序任务ID
     */
    @NotNull(message = "工序任务ID不能为空")
    @Schema(description = "工序任务ID")
    private Long processTaskId;

    /**
     * 扩展信息
     */
    @Schema(description = "生产任务执行信息")
    private Map<String, Object> executeData;

    /**
     * 复核状态
     */
    @Schema(description = "复核状态")
    private String reviewStatus;

    /**
     * 复核人ID
     */
    @Schema(description = "复核人ID")
    private Long reviewerId;

    /**
     * 复核人姓名
     */
    @Schema(description = "复核人姓名")
    private String reviewerName;

    /**
     * 复核时间
     */
    @Schema(description = "复核时间")
    private String reviewTime;
}