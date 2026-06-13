package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.FormTplQuery;
import com.matai.formula.pojo.dto.FormTplCreateDto;
import com.matai.formula.pojo.dto.FormTplUpdateDto;
import com.matai.formula.pojo.vo.FormTplListVo;
import com.matai.formula.service.IFormTplService;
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
 * 表单模板库管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/form-tpl")
@Tag(name = "表单模板库管理", description = "APQP表单模板库管理相关接口")
@RequiredArgsConstructor
public class FormTplController {

    private final IFormTplService formTplService;

    @PostMapping("/list")
    @Operation(summary = "查询表单模板列表", description = "分页查询表单模板列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormTplListVo>> list(@Validated @RequestBody FormTplQuery query) {
        return ResponseUtil.success(formTplService.list(query));
    }

    @PostMapping("/create")
    @Operation(summary = "新建表单模板", description = "创建新的表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated @RequestBody FormTplCreateDto dto) {
        return ResponseUtil.success(formTplService.create(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑表单模板", description = "更新表单模板信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> update(@Validated @RequestBody FormTplUpdateDto dto) {
        return ResponseUtil.success(formTplService.update(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除表单模板", description = "删除表单模板（含引用校验），返回ok/used/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(formTplService.delete(id));
    }
}
