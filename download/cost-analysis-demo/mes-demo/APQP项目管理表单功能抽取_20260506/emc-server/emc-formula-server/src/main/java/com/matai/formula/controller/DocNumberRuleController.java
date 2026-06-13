package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.DocNumberRuleQuery;
import com.matai.formula.pojo.dto.DocNumberRuleSaveDto;
import com.matai.formula.pojo.vo.DocNumberRuleListVo;
import com.matai.formula.service.IDocNumberRuleService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 受控编号规则管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/doc-number-rule")
@Tag(name = "受控编号规则管理", description = "APQP受控编号规则管理相关接口")
@RequiredArgsConstructor
public class DocNumberRuleController {

    private final IDocNumberRuleService docNumberRuleService;

    @PostMapping("/list")
    @Operation(summary = "查询受控编号规则列表", description = "分页查询受控编号规则列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<DocNumberRuleListVo>> list(@Validated @RequestBody DocNumberRuleQuery query) {
        return ResponseUtil.success(docNumberRuleService.list(query));
    }

    @PostMapping("/save")
    @Operation(summary = "保存受控编号规则", description = "新增或编辑受控编号规则",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> save(@Validated @RequestBody DocNumberRuleSaveDto dto) {
        return ResponseUtil.success(docNumberRuleService.save(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除受控编号规则", description = "删除受控编号规则，返回ok/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(docNumberRuleService.delete(id));
    }
}
