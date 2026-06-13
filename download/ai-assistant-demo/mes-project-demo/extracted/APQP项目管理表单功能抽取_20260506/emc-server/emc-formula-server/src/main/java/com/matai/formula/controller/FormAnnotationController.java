package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.FormAnnotationQuery;
import com.matai.formula.pojo.dto.FormAnnotationSaveDto;
import com.matai.formula.pojo.vo.FormAnnotationListVo;
import com.matai.formula.service.IFormAnnotationService;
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
 * 批注/注意事项管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/form-annotation")
@Tag(name = "批注/注意事项管理", description = "APQP表单批注/注意事项管理相关接口")
@RequiredArgsConstructor
public class FormAnnotationController {

    private final IFormAnnotationService formAnnotationService;

    @PostMapping("/list")
    @Operation(summary = "查询批注列表", description = "分页查询批注列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormAnnotationListVo>> list(@Validated @RequestBody FormAnnotationQuery query) {
        return ResponseUtil.success(formAnnotationService.list(query));
    }

    @PostMapping("/save")
    @Operation(summary = "保存批注", description = "新增或编辑批注",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> save(@Validated @RequestBody FormAnnotationSaveDto dto) {
        return ResponseUtil.success(formAnnotationService.save(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除批注", description = "删除批注，返回ok/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(formAnnotationService.delete(id));
    }
}
