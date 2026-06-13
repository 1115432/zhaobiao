package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.dto.DevelopmentPlanSaveDto;
import com.matai.formula.pojo.vo.DevelopmentPlanVo;
import com.matai.formula.pojo.vo.ImportResultVo;
import com.matai.formula.service.IDevelopmentPlanService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 开发计划控制器
 *
 * @author AI
 * @date 2026-01-23
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/development-plan")
@Tag(name = "开发计划管理", description = "APQP开发计划相关接口")
@RequiredArgsConstructor
public class DevelopmentPlanController {

    private final IDevelopmentPlanService developmentPlanService;

    @PostMapping("/list/{projectId}")
    @Operation(summary = "获取项目开发计划列表", description = "获取项目开发计划列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<DevelopmentPlanVo>> list(@PathVariable Long projectId) {
        return ResponseUtil.success(developmentPlanService.listByProjectId(projectId));
    }

    @PostMapping("/save")
    @Operation(summary = "保存开发计划", description = "保存开发计划",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> save(@Validated @RequestBody DevelopmentPlanSaveDto dto) {
        return ResponseUtil.success(developmentPlanService.save(dto));
    }

    @GetMapping("/template/{projectId}")
    @Operation(summary = "下载导入模板", description = "下载开发计划导入模板",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public void downloadTemplate(@PathVariable Long projectId, HttpServletResponse response) throws IOException {
        byte[] data = developmentPlanService.generateTemplate(projectId);

        String fileName = URLEncoder.encode("开发计划导入模板.xlsx", StandardCharsets.UTF_8);
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
        response.setContentLength(data.length);
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }

    @PostMapping("/import")
    @Operation(summary = "导入开发计划", description = "导入开发计划Excel文件",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<ImportResultVo> importPlan(@RequestParam("projectId") Long projectId,
                                        @RequestParam("file") MultipartFile file) {
        return ResponseUtil.success(developmentPlanService.importPlan(projectId, file));
    }
}
