package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 阶段主数据编辑数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "阶段主数据编辑数据传输对象")
public class StageTplUpdateDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "阶段ID")
    private Long id;

    @NotBlank(message = "阶段名称不能为空")
    @Size(max = 100, message = "阶段名称最大长度为100字符")
    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "阶段排序（数值越小越靠前）")
    private Integer stageOrder;

    @Size(max = 500, message = "阶段描述最大长度为500字符")
    @Schema(description = "阶段描述")
    private String description;

    @Schema(description = "启用状态（1-启用，0-停用）")
    private Integer enabled;
}
