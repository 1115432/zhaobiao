package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 受控编号规则查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "受控编号规则查询对象")
public class DocNumberRuleQuery extends BaseQuery {

    @Schema(description = "规则名称（可选，用于筛选）")
    private String ruleName;

    @Schema(description = "启用状态（可选，1-启用，0-停用）")
    private Integer enabled;
}
