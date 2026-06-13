package com.singulo.agentmanager.server.dao;

import java.util.List;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.RagKbListQuery;
import com.singulo.agentmanager.server.entity.RagCapacity;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;

/**
 * RAG知识库数据访问接口
 */
public interface RagKbDao {

    int insert(RagKnowledgeBase entity, EntityContext context);

    int update(RagKnowledgeBase entity, EntityContext context);

    int softDelete(Long id, EntityContext context);

    RagKnowledgeBase findById(Long id, EntityContext context);

    List<RagKnowledgeBase> findByUserAndTenant(EntityContext context);

    /**
     * 条件查询知识库列表（替代多组 findByX）
     */
    List<RagKnowledgeBase> findByQuery(RagKbListQuery query, EntityContext context);

    RagCapacity findCapacity(String ownerType, Long ownerId, EntityContext context);

    int insertCapacity(RagCapacity entity, EntityContext context);

    int updateUsedCapacity(String ownerType, Long ownerId, long delta, EntityContext context);
}
