package com.singulo.agentmanager.server.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.response.RagFileResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeFile;

/**
 * RAG知识库文件管理业务逻辑接口
 */
public interface RagFileService {

    RagKnowledgeFile uploadFile(Long kbId, MultipartFile file, EntityContext context);

    boolean deleteFile(Long id, EntityContext context);

    List<RagFileResponse> listFiles(Long kbId, EntityContext context);

    boolean reparseFile(Long id, EntityContext context);
}
