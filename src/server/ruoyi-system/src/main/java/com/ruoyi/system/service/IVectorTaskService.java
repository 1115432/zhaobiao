package com.ruoyi.system.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.system.domain.RagKnowledgeFile;

/**
 * RAG文件与向量化任务服务
 */
public interface IVectorTaskService
{
    RagKnowledgeFile uploadFile(Long kbId, MultipartFile file, Long userId);

    void deleteFile(Long fileId, Long userId);

    List<RagKnowledgeFile> listFiles(Long kbId);

    void reparseFile(Long fileId, Long userId);

    void executeParseTask(Long taskId);
}
