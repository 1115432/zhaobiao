package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.RagKnowledgeFile;
import com.ruoyi.system.domain.dto.RagKbCreateRequest;
import com.ruoyi.system.domain.dto.RagMcpSearchRequest;
import com.ruoyi.system.domain.vo.RagCapacityVO;
import com.ruoyi.system.domain.vo.RagMcpSearchResponse;
import com.ruoyi.system.domain.vo.SearchResultVO;

/**
 * RAG知识库服务接口
 */
public interface IRagKnowledgeService
{
    Long createKnowledgeBase(RagKbCreateRequest request, Long userId);

    void updateKnowledgeBase(Long id, RagKbCreateRequest request, Long userId);

    void deleteKnowledgeBase(Long id, Long userId);

    RagKnowledgeBase getKnowledgeBase(Long id);

    List<RagKnowledgeBase> listKnowledgeBases(Long userId, String attr);

    RagCapacityVO getCapacity(Long userId);

    List<SearchResultVO> search(Long kbId, String query, int topK, Double threshold);

    List<SearchResultVO> searchByProjectMount(Long projectId, String query, int limit);

    RagMcpSearchResponse mcpSearch(RagMcpSearchRequest request, Long defaultProjectId);

    /** 校验当前用户是否有权编辑指定知识库（上传/删除/重解析文件等写操作） */
    void assertCanEditKb(Long kbId, Long userId);
}
