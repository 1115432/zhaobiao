package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 测试任务开始DTO
 *
 * @author AI Assistant
 * @date 2025/10/24
 */
@Data
@Schema(description = "测试任务开始DTO")
public class TestTaskStartDto {
    
    @Schema(description = "测试任务ID", required = true)
    @NotNull(message = "测试任务ID不能为空")
    private Long testTaskId;
    
}
