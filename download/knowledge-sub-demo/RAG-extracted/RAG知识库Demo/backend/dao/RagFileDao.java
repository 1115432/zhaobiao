package com.singulo.agentmanager.server.dao;

import java.util.List;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.RagFileQuery;
import com.singulo.agentmanager.server.entity.RagKnowledgeFile;

/**
 * RAG知识库文件数据访问接口
 */
public interface RagFileDao {

    int insert(RagKnowledgeFile entity, EntityContext context);

    int update(RagKnowledgeFile entity, EntityContext context);

    int deleteById(Long id, EntityContext context);

    RagKnowledgeFile findById(Long id, EntityContext context);

    List<RagKnowledgeFile> findByQuery(RagFileQuery query, EntityContext context);

    int batchDeleteByKbId(Long kbId, EntityContext context);
}
