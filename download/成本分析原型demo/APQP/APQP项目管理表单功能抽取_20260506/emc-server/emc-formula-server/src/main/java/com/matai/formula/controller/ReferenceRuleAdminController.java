package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.FormReferenceRulePersistDto;
import com.matai.formula.pojo.vo.FormReferenceRuleVo;
import com.matai.formula.service.IReferenceRuleAdminService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * APQP 表单引用规则管理 API（表 SSOT，物化至 reference_rules_json）
 *
 * @author AI
 * @date 2026-04-01
 */
@RestController
@RequestMapping("/api/emc-formula/admin/form-tpl/{formTplId}/reference-rules")
@Tag(name = "表单引用规则管理")
@RequiredArgsConstructor
public class ReferenceRuleAdminController {

    private final IReferenceRuleAdminService referenceRuleAdminService;

    @GetMapping
    @Operation(summary = "引用规则列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormReferenceRuleVo>> list(@PathVariable Long formTplId) {
        return ResponseUtil.success(referenceRuleAdminService.listByFormTplId(formTplId));
    }

    @GetMapping("/{ruleId}")
    @Operation(summary = "引用规则详情",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormReferenceRuleVo> detail(@PathVariable Long formTplId, @PathVariable String ruleId) {
        return ResponseUtil.success(referenceRuleAdminService.getByRuleId(formTplId, ruleId));
    }

    @PostMapping("/validate")
    @Operation(summary = "仅校验规则不落库",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> validate(@PathVariable Long formTplId,
                            @RequestParam(defaultValue = "false") boolean forUpdate,
                            @RequestBody @Valid FormReferenceRulePersistDto dto) {
        referenceRuleAdminService.validate(formTplId, dto, forUpdate);
        return ResponseUtil.success();
    }

    @PostMapping
    @Operation(summary = "新建引用规则",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@PathVariable Long formTplId, @RequestBody @Valid FormReferenceRulePersistDto dto) {
        return ResponseUtil.success(referenceRuleAdminService.create(formTplId, dto));
    }

    @PutMapping("/{ruleId}")
    @Operation(summary = "更新引用规则",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@PathVariable Long formTplId,
                         @PathVariable String ruleId,
                         @RequestBody @Valid FormReferenceRulePersistDto dto) {
        referenceRuleAdminService.update(formTplId, ruleId, dto);
        return ResponseUtil.success();
    }

    @DeleteMapping("/{ruleId}")
    @Operation(summary = "删除引用规则（软删并物化）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@PathVariable Long formTplId, @PathVariable String ruleId) {
        referenceRuleAdminService.delete(formTplId, ruleId);
        return ResponseUtil.success();
    }

    @PostMapping("/rebuild")
    @Operation(summary = "按当前表数据重新物化 reference_rules_json",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> rebuild(@PathVariable Long formTplId) {
        referenceRuleAdminService.rebuildMaterializedJson(formTplId);
        return ResponseUtil.success();
    }
}
