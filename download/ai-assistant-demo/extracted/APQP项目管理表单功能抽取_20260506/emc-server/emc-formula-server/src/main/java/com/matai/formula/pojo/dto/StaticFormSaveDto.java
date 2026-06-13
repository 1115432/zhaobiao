package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 静态表单保存请求
 */
@Data
@Schema(description = "静态表单保存请求")
public class StaticFormSaveDto {

    @NotNull(message = "表单实例ID不能为空")
    @Schema(description = "表单实例ID")
    private Long projectFormId;

    @Schema(description = "新版标准化表单数据")
    private Map<String, Object> formData;

    @Schema(description = "模板版本")
    private String templateVersion;

    @Schema(description = "客户端修订版本")
    private Integer clientRevision;
}
