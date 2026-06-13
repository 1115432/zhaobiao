package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 受控编号规则保存数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "受控编号规则保存数据传输对象")
public class DocNumberRuleSaveDto {

    @Schema(description = "规则ID（新增时为空，编辑时必填）")
    private Long id;

    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称最大长度为100字符")
    @Schema(description = "规则名称")
    private String ruleName;

    @NotBlank(message = "规则表达式不能为空")
    @Size(max = 500, message = "规则表达式最大长度为500字符")
    @Schema(description = "规则表达式")
    private String ruleExpr;

    @Schema(description = "启用状态（1-启用，0-停用，默认1）")
    private Integer enabled;
}
