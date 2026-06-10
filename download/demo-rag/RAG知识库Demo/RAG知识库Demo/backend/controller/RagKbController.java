package com.singulo.agentmanager.adapter.web;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.dto.response.ApiResponse;
import com.singulo.agentmanager.server.dto.request.RagKbRequest;
import com.singulo.agentmanager.server.dto.request.RagMcpSearchRequest;
import com.singulo.agentmanager.server.dto.response.RagCapacityResponse;
import com.singulo.agentmanager.server.dto.response.RagMcpSearchResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;
import com.singulo.agentmanager.server.service.RagKbService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * RAG知识库管理控制器
 */
@RestController
@RequestMapping("/api/rag/kb")
public class RagKbController {

    private static final Logger logger = LoggerFactory.getLogger(RagKbController.class);

    @Autowired
    private RagKbService ragKbService;

    /**
     * 创建知识库
     */
    @PostMapping
    public ApiResponse<Long> createKb(@RequestBody RagKbRequest request, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            Long id = ragKbService.createKb(request, context);
            return ApiResponse.success(id);
        } catch (Exception e) {
            logger.error("创建知识库失败, name={}, 错误: {}", request.getName(), e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 更新知识库
     */
    @PutMapping("/{id}")
    public ApiResponse<Boolean> updateKb(@PathVariable String id, @RequestBody RagKbRequest request,
                                          HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            boolean result = ragKbService.updateKb(Long.parseLong(id), request, context);
            return ApiResponse.success(result);
        } catch (Exception e) {
            logger.error("更新知识库失败, id={}, 错误: {}", id, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除知识库
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> deleteKb(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            boolean result = ragKbService.deleteKb(Long.parseLong(id), context);
            return ApiResponse.success(result);
        } catch (Exception e) {
            logger.error("删除知识库失败, id={}, 错误: {}", id, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户知识库列表（含全局）
     */
    @GetMapping("/list")
    public ApiResponse<List<RagKnowledgeBase>> listKb(
            @RequestParam(required = false) String attr,
            HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            List<RagKnowledgeBase> list = ragKbService.listByUser(context, attr);
            return ApiResponse.success(list);
        } catch (Exception e) {
            logger.error("获取知识库列表失败, 错误: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取知识库详情
     */
    @GetMapping("/{id}")
    public ApiResponse<RagKnowledgeBase> getKbDetail(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            RagKnowledgeBase kb = ragKbService.getKbDetail(Long.parseLong(id), context);
            return ApiResponse.success(kb);
        } catch (Exception e) {
            logger.error("获取知识库详情失败, id={}, 错误: {}", id, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户容量信息
     */
    @GetMapping("/capacity")
    public ApiResponse<RagCapacityResponse> getCapacity(HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            RagCapacityResponse capacity = ragKbService.getCapacity(context);
            return ApiResponse.success(capacity);
        } catch (Exception e) {
            logger.error("获取容量信息失败, 错误: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * MCP 知识库向量检索（get_file_by_rag）
     */
    @PostMapping("/mcp/search")
    public ApiResponse<RagMcpSearchResponse> mcpSearchByKeywords(@RequestBody RagMcpSearchRequest request,
            HttpServletRequest httpRequest) {
        try {
            RagMcpSearchResponse data = ragKbService.searchByKeywordsForMcp(request, httpRequest);
            if (data.getWarning() != null && !data.getWarning().isEmpty()) {
                return ApiResponse.success(data.getWarning(), data);
            }
            return ApiResponse.success(data);
        } catch (IllegalArgumentException e) {
            logger.warn("MCP RAG search bad request: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            logger.error("MCP RAG search failed", e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
