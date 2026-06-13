package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 评审处理数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "评审处理数据传输对象")
public class ReviewHandleDto {

    @NotNull(message = "评审任务ID不能为空")
    @Schema(description = "评审任务ID")
    private Long reviewTaskId;

    @NotBlank(message = "评审结论不能为空")
    @Size(max = 50, message = "评审结论最大长度为50字符")
    @Schema(description = "评审结论（通过/驳回）")
    private String conclusion;

    @Size(max = 2000, message = "评审意见最大长度为2000字符")
    @Schema(description = "评审意见")
    private String opinion;
}
