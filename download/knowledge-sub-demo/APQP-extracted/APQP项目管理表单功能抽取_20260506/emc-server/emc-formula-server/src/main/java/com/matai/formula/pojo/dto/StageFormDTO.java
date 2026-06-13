package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 阶段表单模板数据传输对象
 * 用于接收前端提交的阶段表单模板添加请求
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "阶段表单模板数据传输对象")
public class StageFormDTO {

    @Schema(description = "表单模板ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "表单模板ID列表不能为空")
    private List<Long> formTplIds;
}
