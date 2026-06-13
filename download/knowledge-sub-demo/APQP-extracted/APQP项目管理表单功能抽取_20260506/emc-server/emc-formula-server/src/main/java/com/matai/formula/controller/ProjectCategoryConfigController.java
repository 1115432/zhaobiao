package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.ProjectCategoryConfigQuery;
import com.matai.formula.pojo.dto.ProjectCategoryDTO;
import com.matai.formula.pojo.dto.StageConfigDTO;
import com.matai.formula.pojo.dto.StageFormDTO;
import com.matai.formula.pojo.dto.UpdateStageConfigDTO;
import com.matai.formula.pojo.vo.FormMetaVO;
import com.matai.formula.pojo.vo.FormTemplateVO;
import com.matai.formula.pojo.vo.ProjectCategoryVO;
import com.matai.formula.pojo.vo.StageConfigVO;
import com.matai.formula.service.IFormTemplatePoolService;
import com.matai.formula.service.IFormTplMetaService;
import com.matai.formula.service.IProjectCategoryConfigService;
import com.matai.formula.service.IStageConfigService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目分类配置控制器
 * 提供项目分类管理和流程配置管理的HTTP接口
 *
 * @author AI
 * @date 2026-01-09
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/project-category-config")
@Tag(name = "项目分类配置管理", description = "项目分类与流程配置相关接口")
@RequiredArgsConstructor
public class ProjectCategoryConfigController {

    private final IProjectCategoryConfigService projectCategoryConfigService;
    private final IStageConfigService stageConfigService;
    private final IFormTemplatePoolService formTemplatePoolService;
    private final IFormTplMetaService formTplMetaService;

    // ==================== 项目分类管理接口 ====================

    @PostMapping("/list")
    @Operation(summary = "查询项目分类列表", description = "查询项目分类列表，支持按名称模糊查询",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<ProjectCategoryVO>> listCategories(@RequestBody ProjectCategoryConfigQuery query) {
        return ResponseUtil.success(projectCategoryConfigService.listCategories(query));
    }

    @PostMapping("/create")
    @Operation(summary = "创建项目分类", description = "创建新的项目分类",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectCategoryVO> createCategory(@Validated @RequestBody ProjectCategoryDTO dto) {
        return ResponseUtil.success(projectCategoryConfigService.createCategory(dto));
    }

    @PostMapping("/update/{id}")
    @Operation(summary = "更新项目分类", description = "更新项目分类信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectCategoryVO> updateCategory(
            @Parameter(description = "项目分类ID") @PathVariable Long id,
            @Validated @RequestBody ProjectCategoryDTO dto) {
        return ResponseUtil.success(projectCategoryConfigService.updateCategory(id, dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除项目分类", description = "删除项目分类（含引用校验）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> deleteCategory(@Parameter(description = "项目分类ID") @PathVariable Long id) {
        projectCategoryConfigService.deleteCategory(id);
        return ResponseUtil.success();
    }

    @PostMapping("/enable/{id}")
    @Operation(summary = "启用项目分类", description = "启用项目分类（需先完成流程配置）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> enableCategory(@Parameter(description = "项目分类ID") @PathVariable Long id) {
        projectCategoryConfigService.enableCategory(id);
        return ResponseUtil.success();
    }

    @PostMapping("/disable/{id}")
    @Operation(summary = "停用项目分类", description = "停用项目分类",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> disableCategory(@Parameter(description = "项目分类ID") @PathVariable Long id) {
        projectCategoryConfigService.disableCategory(id);
        return ResponseUtil.success();
    }

    // ==================== 流程配置管理接口 ====================

    @GetMapping("/{id}/stage-config")
    @Operation(summary = "查询流程配置", description = "查询项目分类的流程配置（阶段和表单模板）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<StageConfigVO>> getStageConfig(
            @Parameter(description = "项目分类ID") @PathVariable Long id) {
        return ResponseUtil.success(stageConfigService.getStageConfig(id));
    }

    @PostMapping("/{id}/stage-config")
    @Operation(summary = "更新流程配置", description = "更新项目分类的完整流程配置",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> updateStageConfig(
            @Parameter(description = "项目分类ID") @PathVariable Long id,
            @RequestBody UpdateStageConfigDTO dto) {
        stageConfigService.updateStageConfig(id, dto);
        return ResponseUtil.success();
    }

    @PostMapping("/{id}/stages/create")
    @Operation(summary = "添加阶段", description = "向项目分类添加新阶段",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<StageConfigVO> addStage(
            @Parameter(description = "项目分类ID") @PathVariable Long id,
            @Validated @RequestBody StageConfigDTO dto) {
        return ResponseUtil.success(stageConfigService.addStage(id, dto));
    }

    @PostMapping("/stages/update/{id}")
    @Operation(summary = "更新阶段", description = "更新阶段信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<StageConfigVO> updateStage(
            @Parameter(description = "阶段配置ID") @PathVariable Long id,
            @Validated @RequestBody StageConfigDTO dto) {
        return ResponseUtil.success(stageConfigService.updateStage(id, dto));
    }

    @PostMapping("/stages/delete/{id}")
    @Operation(summary = "删除阶段", description = "删除阶段（含引用校验）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> deleteStage(@Parameter(description = "阶段配置ID") @PathVariable Long id) {
        stageConfigService.deleteStage(id);
        return ResponseUtil.success();
    }

    @PostMapping("/stages/{id}/forms/add")
    @Operation(summary = "添加表单模板", description = "向阶段添加表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> addFormTemplates(
            @Parameter(description = "阶段配置ID") @PathVariable Long id,
            @Validated @RequestBody StageFormDTO dto) {
        stageConfigService.addFormTemplates(id, dto.getFormTplIds());
        return ResponseUtil.success();
    }

    @PostMapping("/stage-forms/delete/{id}")
    @Operation(summary = "移除表单模板", description = "从阶段移除表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> removeFormTemplate(
            @Parameter(description = "阶段表单关联ID") @PathVariable Long id) {
        stageConfigService.removeFormTemplate(id);
        return ResponseUtil.success();
    }

    @PostMapping("/stage-forms/{id}/move")
    @Operation(summary = "调整表单模板顺序", description = "调整表单模板在阶段内的顺序",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> moveFormTemplate(
            @Parameter(description = "阶段表单关联ID") @PathVariable Long id,
            @Parameter(description = "移动方向（up/down）") @RequestParam String direction) {
        stageConfigService.moveFormTemplate(id, direction);
        return ResponseUtil.success();
    }

    // ==================== 表单模板池接口 ====================

    @GetMapping("/form-templates")
    @Operation(summary = "查询表单模板池", description = "查询所有可用的表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormTemplateVO>> getFormTemplatePool() {
        return ResponseUtil.success(formTemplatePoolService.getTemplatePool());
    }

    @GetMapping("/form-templates/group/{groupName}")
    @Operation(summary = "按分组查询表单模板", description = "按分组查询表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormTemplateVO>> getFormTemplatesByGroup(
            @Parameter(description = "分组名称") @PathVariable String groupName) {
        return ResponseUtil.success(formTemplatePoolService.getTemplatesByGroup(groupName));
    }

    @GetMapping("/form-templates/search")
    @Operation(summary = "搜索表单模板", description = "按关键字搜索表单模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormTemplateVO>> searchFormTemplates(
            @Parameter(description = "搜索关键字") @RequestParam(required = false) String keyword) {
        return ResponseUtil.success(formTemplatePoolService.searchTemplates(keyword));
    }

    // ==================== 表单预览元数据接口 ====================

    @GetMapping("/form-template/preview-meta/{formTplId}")
    @Operation(summary = "获取表单预览元数据", description = "根据表单模板ID获取预览元数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormMetaVO> getPreviewMeta(
            @Parameter(description = "表单模板ID") @PathVariable Long formTplId) {
        return ResponseUtil.success(formTplMetaService.getPreviewMeta(formTplId));
    }

    @GetMapping("/form-template/preview-meta/by-page-key/{pageKey}")
    @Operation(summary = "根据页面标识获取表单预览元数据", description = "根据页面标识获取预览元数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormMetaVO> getPreviewMetaByPageKey(
            @Parameter(description = "页面标识") @PathVariable String pageKey) {
        return ResponseUtil.success(formTplMetaService.getPreviewMetaByPageKey(pageKey));
    }

    @GetMapping("/form-template/preview-meta/{formTplId}/exists")
    @Operation(summary = "检查表单是否有预览定义", description = "检查表单模板是否配置了预览定义",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> hasPreviewMeta(
            @Parameter(description = "表单模板ID") @PathVariable Long formTplId) {
        return ResponseUtil.success(formTplMetaService.hasPreviewMeta(formTplId));
    }
}
