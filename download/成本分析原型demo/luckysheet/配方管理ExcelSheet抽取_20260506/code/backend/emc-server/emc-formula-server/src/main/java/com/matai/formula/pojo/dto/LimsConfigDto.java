package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data @Schema(description = "LIMS/MES接口配置DTO")
public class LimsConfigDto {
    @NotBlank(message = "接口名称不能为空") private String interfaceName;
    @NotBlank(message = "来源系统不能为空") private String sourceSystem;
    @NotBlank(message = "接口地址不能为空") private String interfaceUrl;
    private String interfaceType;
    private String syncFrequency;
}
