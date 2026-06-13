package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.StaticFormSaveDto;
import com.matai.formula.service.IStaticFormService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 静态表单数据控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/static-form")
@Tag(name = "静态表单数据", description = "APQP静态表单数据读写相关接口")
@RequiredArgsConstructor
public class StaticFormController {

    private final IStaticFormService staticFormService;

    @PostMapping("/{pageKey}/get")
    @Operation(summary = "获取静态表单数据", description = "按页面标识获取静态表单数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Map<String, Object>> get(
            @PathVariable String pageKey,
            @RequestParam Long projectFormId,
            @RequestParam(required = false) Integer revision) {
        return ResponseUtil.success(staticFormService.get(pageKey, projectFormId, revision));
    }

    @PostMapping("/{pageKey}/save")
    @Operation(summary = "保存静态表单数据", description = "按页面标识保存静态表单数据（草稿）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> save(
            @PathVariable String pageKey,
            @Validated @RequestBody StaticFormSaveDto dto) {
        return ResponseUtil.success(staticFormService.save(pageKey, dto));
    }
}
