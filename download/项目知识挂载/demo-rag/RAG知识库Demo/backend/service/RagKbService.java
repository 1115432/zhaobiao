package com.singulo.agentmanager.server.service;

import java.util.List;
import java.util.Map;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.request.RagKbRequest;
import com.singulo.agentmanager.server.dto.request.RagMcpSearchRequest;
import com.singulo.agentmanager.server.dto.response.RagCapacityResponse;
import com.singulo.agentmanager.server.dto.response.RagMcpSearchResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;

import jakarta.servlet.http.HttpServletRequest;

/**
 * RAG知识库业务逻辑接口
 */
public interface RagKbService {

    Long createKb(RagKbRequest request, EntityContext context);

    boolean updateKb(Long id, RagKbRequest request, EntityContext context);

    boolean deleteKb(Long id, EntityContext context);

    RagKnowledgeBase getKbDetail(Long id, EntityContext context);

    List<RagKnowledgeBase> listByUser(EntityContext context);

    /**
     * @param attrFilter 可选，按 attr 精确筛选（global/project/personal）
     */
    List<RagKnowledgeBase> listByUser(EntityContext context, String attrFilter);

    RagCapacityResponse getCapacity(EntityContext context);

    Map<String, Object> getVectorStats(Long id, EntityContext context);

    /**
     * MCP get_file_by_rag：多关键词向量检索，返回 file_id 列表
     */
    RagMcpSearchResponse searchByKeywordsForMcp(RagMcpSearchRequest request, HttpServletRequest httpRequest);
}
