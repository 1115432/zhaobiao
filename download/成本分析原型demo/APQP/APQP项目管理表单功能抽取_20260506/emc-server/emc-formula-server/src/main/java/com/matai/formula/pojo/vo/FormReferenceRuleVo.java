package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.dto.FormReferenceRulePersistDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 引用规则 VO（含库字段）
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "引用规则详情")
public class FormReferenceRuleVo extends FormReferenceRulePersistDto {

    @Schema(description = "主键")
    private Long id;
}
