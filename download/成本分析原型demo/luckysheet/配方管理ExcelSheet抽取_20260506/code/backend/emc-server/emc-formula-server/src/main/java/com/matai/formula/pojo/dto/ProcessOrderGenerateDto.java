package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量生成工序单请求参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "批量生成工序单请求参数")
public class ProcessOrderGenerateDto {

    @Schema(description = "工序任务ID列表")
    @NotEmpty(message = "工序任务ID列表不能为空")
    private List<Long> processTaskIds;
}
