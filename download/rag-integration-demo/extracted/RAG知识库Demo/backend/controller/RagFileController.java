package com.singulo.agentmanager.adapter.web;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.dto.response.ApiResponse;
import com.singulo.agentmanager.server.dto.response.RagFileResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeFile;
import com.singulo.agentmanager.server.service.RagFileService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * RAG知识库文件管理控制器
 */
@RestController
@RequestMapping("/api/rag/file")
public class RagFileController {

    private static final Logger logger = LoggerFactory.getLogger(RagFileController.class);

    @Autowired
    private RagFileService ragFileService;

    /**
     * 上传文件到指定知识库
     */
    @PostMapping("/upload")
    public ApiResponse<RagKnowledgeFile> uploadFile(@RequestParam("kbId") String kbId,
                                                     @RequestParam("file") MultipartFile file,
                                                     HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            RagKnowledgeFile result = ragFileService.uploadFile(Long.parseLong(kbId), file, context);
            return ApiResponse.success(result);
        } catch (Exception e) {
            logger.error("上传文件失败, kbId={}, 错误: {}", kbId, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除单个文件
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> deleteFile(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            boolean result = ragFileService.deleteFile(Long.parseLong(id), context);
            return ApiResponse.success(result);
        } catch (Exception e) {
            logger.error("删除文件失败, id={}, 错误: {}", id, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取知识库文件列表
     */
    @GetMapping("/list")
    public ApiResponse<List<RagFileResponse>> listFiles(@RequestParam("kbId") String kbId,
                                                         HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            List<RagFileResponse> list = ragFileService.listFiles(Long.parseLong(kbId), context);
            return ApiResponse.success(list);
        } catch (Exception e) {
            logger.error("获取文件列表失败, kbId={}, 错误: {}", kbId, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 重新解析失败文件
     */
    @PostMapping("/{id}/reparse")
    public ApiResponse<Boolean> reparseFile(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            EntityContext context = EntityContext.fromRequest(httpRequest);
            boolean result = ragFileService.reparseFile(Long.parseLong(id), context);
            return ApiResponse.success(result);
        } catch (Exception e) {
            logger.error("重新解析文件失败, id={}, 错误: {}", id, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
