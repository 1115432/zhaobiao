package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 受控编号规则列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "受控编号规则列表视图对象")
public class DocNumberRuleListVo {

    @Schema(description = "规则ID")
    private Long id;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "规则表达式")
    private String ruleExpr;

    @Schema(description = "启用状态（1-启用，0-停用）")
    private Integer enabled;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
