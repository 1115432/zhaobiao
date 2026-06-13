package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data @Schema(description = "数据映射DTO")
public class LimsMappingDto {
    @NotBlank(message = "来源系统不能为空") private String sourceSystem;
    @NotBlank(message = "映射至模块不能为空") private String targetModule;
    @NotBlank(message = "外部字段不能为空") private String externalField;
    @NotBlank(message = "本系统字段不能为空") private String localField;
    private String dataType;
    private Boolean isEnabled;
}
