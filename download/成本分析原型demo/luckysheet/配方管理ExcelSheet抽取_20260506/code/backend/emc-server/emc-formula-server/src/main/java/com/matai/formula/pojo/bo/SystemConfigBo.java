package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.pojo.entity.SystemConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 通用配置BO
 *
 * @author Matai
 * @date 2025-09-02
 */
@AutoMapper(target = SystemConfig.class)
@Data
@Schema(description = "通用配置请求对象")
public class SystemConfigBo {

    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "配置名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "配置名称不能为空")
    @Size(max = 255, message = "配置名称不能超过255个字符")
    private String name;

    @Schema(description = "配置值（JSON格式）")
    @Size(max = 5000, message = "配置值不能超过5000个字符")
    private String json;
}