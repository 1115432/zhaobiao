package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核人验证DTO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 审核人验证参数
 */
@Data
@Schema(description = "审核人验证参数")
public class AuditorVerificationDto {

    /**
     * 复核人ID
     */
    @NotNull(message = "复核人ID不能为空")
    @Schema(description = "复核人ID")
    private String username;

    /**
     * 复核人密码
     */
    @NotNull(message = "复核人密码不能为空")
    @Schema(description = "复核人密码")
    private String password;
}