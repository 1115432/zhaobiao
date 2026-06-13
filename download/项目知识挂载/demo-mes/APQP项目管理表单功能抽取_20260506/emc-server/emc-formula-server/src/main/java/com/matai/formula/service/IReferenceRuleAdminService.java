package com.matai.formula.service;

import com.matai.formula.pojo.dto.FormReferenceRulePersistDto;
import com.matai.formula.pojo.vo.FormReferenceRuleVo;

import java.util.List;

/**
 * APQP 表单引用规则管理（表存储 + 物化 JSON）
 *
 * @author AI
 * @date 2026-04-01
 */
public interface IReferenceRuleAdminService {

    List<FormReferenceRuleVo> listByFormTplId(Long formTplId);

    FormReferenceRuleVo getByRuleId(Long formTplId, String ruleId);

    void validate(Long formTplId, FormReferenceRulePersistDto dto, boolean forUpdate);

    Long create(Long formTplId, FormReferenceRulePersistDto dto);

    void update(Long formTplId, String ruleId, FormReferenceRulePersistDto dto);

    void delete(Long formTplId, String ruleId);

    void rebuildMaterializedJson(Long formTplId);
}
