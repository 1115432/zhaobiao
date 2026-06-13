package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 保存开发计划请求DTO
 *
 * @author AI
 * @date 2026-01-23
 */
@Data
@Schema(description = "保存开发计划请求DTO")
public class DevelopmentPlanSaveDto {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目ID")
    private Long projectId;

    @NotNull(message = "计划项列表不能为空")
    @Valid
    @Schema(description = "计划项列表")
    private List<DevelopmentPlanItemDto> items;
}
