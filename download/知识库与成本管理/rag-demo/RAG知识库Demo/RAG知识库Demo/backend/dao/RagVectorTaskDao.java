package com.singulo.agentmanager.server.dao;

import java.util.List;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.entity.RagVectorTask;

/**
 * RAG向量任务数据访问接口
 */
public interface RagVectorTaskDao {

    int insert(RagVectorTask entity, EntityContext context);

    int update(RagVectorTask entity, EntityContext context);

    int softDelete(Long id, EntityContext context);

    RagVectorTask findById(Long id, EntityContext context);

    List<RagVectorTask> findByKbId(Long kbId, EntityContext context);

    List<RagVectorTask> findByFileId(Long fileId, EntityContext context);

    int updateStatus(Long id, Integer status, EntityContext context);
}
