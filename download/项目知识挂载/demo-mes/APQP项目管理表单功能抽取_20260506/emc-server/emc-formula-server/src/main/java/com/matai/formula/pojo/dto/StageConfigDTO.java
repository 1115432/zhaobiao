package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 阶段配置数据传输对象
 * 用于接收前端提交的阶段创建/编辑请求
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "阶段配置数据传输对象")
public class StageConfigDTO {

    @Schema(description = "阶段名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "阶段名称不能为空")
    @Size(max = 30, message = "阶段名称不能超过30字符")
    private String stageName;
}
