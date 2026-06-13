package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 项目表单提交请求
 */
@Data
@Schema(description = "项目表单提交请求")
public class ProjectFormSubmitDto {

    @NotNull(message = "表单ID不能为空")
    @Schema(description = "表单ID")
    private Long id;

    @Schema(description = "旧版表单内容")
    private Map<String, Object> formContent;

    @Schema(description = "模板版本")
    private String templateVersion;
}
