package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.ProjectQuery;
import com.matai.formula.pojo.dto.ProjectCreateDto;
import com.matai.formula.pojo.dto.ProjectSwitchCategoryDto;
import com.matai.formula.pojo.dto.ProjectUpdateDto;
import com.matai.formula.pojo.vo.ProjectDetailVo;
import com.matai.formula.pojo.vo.ProjectListVo;
import com.matai.formula.pojo.vo.ProjectStatisticsVo;
import com.matai.formula.service.IProjectService;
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
 * 项目管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/project")
@Tag(name = "项目管理", description = "APQP项目管理相关接口")
@RequiredArgsConstructor
public class ProjectController {

    private final IProjectService projectService;

    @PostMapping("/list")
    @Operation(summary = "查询项目列表", description = "分页查询项目列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<ProjectListVo>> list(@Validated @RequestBody ProjectQuery query) {
        return ResponseUtil.success(projectService.list(query));
    }

    @PostMapping("/create")
    @Operation(summary = "创建项目", description = "创建新项目并生成阶段/表单清单",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated @RequestBody ProjectCreateDto dto) {
        return ResponseUtil.success(projectService.create(dto));
    }

    @PostMapping("/detail/{id}")
    @Operation(summary = "获取项目详情", description = "获取项目详情（含阶段清单、表单清单）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectDetailVo> detail(@PathVariable Long id) {
        return ResponseUtil.success(projectService.detail(id));
    }

    @PostMapping("/switch-category")
    @Operation(summary = "切换产品分类", description = "切换项目的产品分类并补齐表单实例",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> switchCategory(@Validated @RequestBody ProjectSwitchCategoryDto dto) {
        return ResponseUtil.success(projectService.switchCategory(dto));
    }

    @PostMapping("/statistics/{id}")
    @Operation(summary = "获取项目统计信息", description = "获取项目的统计信息（当前阶段、完成量、延期数量等）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ProjectStatisticsVo> statistics(@PathVariable Long id) {
        return ResponseUtil.success(projectService.getStatistics(id));
    }

    @PostMapping("/update")
    @Operation(summary = "更新项目信息", description = "更新项目基本信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> update(@Validated @RequestBody ProjectUpdateDto dto) {
        return ResponseUtil.success(projectService.updateProject(dto));
    }
}
