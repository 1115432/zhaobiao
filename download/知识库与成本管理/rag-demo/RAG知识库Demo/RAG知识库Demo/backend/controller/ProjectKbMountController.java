package com.singulo.agentmanager.adapter.web;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.dto.response.ApiResponse;
import com.singulo.agentmanager.server.dto.request.ProjectKbMountRequest;
import com.singulo.agentmanager.server.dto.response.ProjectMountedKbResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;
import com.singulo.agentmanager.server.service.ProjectKbMountService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 项目挂载知识库接口
 */
@RestController
@RequestMapping("/api/project/kb-mount")
public class ProjectKbMountController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectKbMountController.class);

    @Autowired
    private ProjectKbMountService projectKbMountService;

    @GetMapping("/list")
    public ApiResponse<List<ProjectMountedKbResponse>> list(@RequestParam Long projectId, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            return ApiResponse.success(projectKbMountService.listMounted(projectId, context));
        } catch (Exception e) {
            logger.error("查询已挂载知识库失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/available")
    public ApiResponse<List<RagKnowledgeBase>> available(@RequestParam Long projectId, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            return ApiResponse.success(projectKbMountService.listAvailable(projectId, context));
        } catch (Exception e) {
            logger.error("查询可挂载知识库失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<Long> mount(@RequestBody ProjectKbMountRequest request, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            Long id = projectKbMountService.mount(request, context);
            return ApiResponse.success(id);
        } catch (Exception e) {
            logger.error("挂载知识库失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> unmount(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            boolean ok = projectKbMountService.unmount(Long.parseLong(id), context);
            return ApiResponse.success(ok);
        } catch (Exception e) {
            logger.error("解除挂载失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
