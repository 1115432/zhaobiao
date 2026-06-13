package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.ProjectFormSaveDto;
import com.matai.formula.pojo.dto.ProjectFormSubmitDto;
import com.matai.formula.pojo.vo.ProjectFormDetailVo;
import com.matai.formula.pojo.vo.ProjectFormListVo;
import com.matai.formula.service.IProjectFormService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 项目表单Controller
 *
 * @author AI
 * @date 2026-01-30
 */
@RestController
@RequestMapping("/api/emc-formula/project-form")
@Tag(name = "项目表单API")
@RequiredArgsConstructor
public class ProjectFormController {

    private final IProjectFormService projectFormService;

    /**
     * 获取项目表单列表（已过滤）
     *
     * @param projectId 项目ID
     * @return 项目表单列表
     */
    @GetMapping("/list/{projectId}")
    @Operation(summary = "获取项目表单列表",
            description = "获取项目表单列表（只包含项目分类配置的表单）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectFormListVo> list(@PathVariable Long projectId) {
        return ResponseUtil.success(projectFormService.listByProjectId(projectId));
    }

    /**
     * 获取表单详情
     *
     * @param formId 表单实例ID
     * @return 表单详情
     */
    @PostMapping("/detail/{formId}")
    @Operation(summary = "获取表单详情",
            description = "获取表单详情信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectFormDetailVo> detail(@PathVariable Long formId,
                                         @RequestParam(required = false) Integer revision) {
        return ResponseUtil.success(projectFormService.getDetailById(formId, revision));
    }

    /**
     * 保存表单内容
     *
     * @param formId 表单实例ID
     * @return 保存结果
     */
    @PostMapping("/save/{formId}")
    @Operation(summary = "保存表单内容",
            description = "保存表单填写的内容",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectFormDetailVo> save(@PathVariable Long formId, @RequestBody ProjectFormSaveDto dto) {
        ProjectFormDetailVo result = projectFormService.saveFormContent(formId, dto);
        return ResponseUtil.success(result);
    }

    /**
     * 提交表单（保存内容 + 更新状态 + 自动填充签核字段 + 创建评审任务）
     *
     * @param dto 提交DTO
     * @return 提交结果
     */
    @PostMapping("/submit")
    @Operation(summary = "提交表单",
            description = "提交表单进入评审流程，自动填充制定人/时间等签核字段",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> submit(@Valid @RequestBody ProjectFormSubmitDto dto) {
        boolean result = projectFormService.submitForm(dto);
        return ResponseUtil.success(result);
    }
}
