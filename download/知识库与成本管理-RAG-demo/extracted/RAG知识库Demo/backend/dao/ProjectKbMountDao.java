package com.singulo.agentmanager.server.dao;

import java.util.List;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.ProjectKbMountQuery;
import com.singulo.agentmanager.server.dto.response.ProjectMountedKbResponse;
import com.singulo.agentmanager.server.entity.ProjectKbMount;

/**
 * 项目知识库挂载 DAO
 * 遵循 DAO 层编码规范：insert / update / deleteById / findById / findByQuery / countByQuery；
 * JOIN 场景单独方法 findByQueryWithRagKb。
 */
public interface ProjectKbMountDao {

    int insert(ProjectKbMount entity, EntityContext context);

    int update(ProjectKbMount entity, EntityContext context);

    int deleteById(Long id, EntityContext context);

    ProjectKbMount findById(Long id, EntityContext context);

    List<ProjectKbMount> findByQuery(ProjectKbMountQuery query, EntityContext context);

    long countByQuery(ProjectKbMountQuery query, EntityContext context);

    /**
     * JOIN rag_knowledge_base：按项目查已挂载列表（展示知识库字段）。
     * 要求 {@link ProjectKbMountQuery#getProjectId()} 非空。
     */
    List<ProjectMountedKbResponse> findByQueryWithRagKb(ProjectKbMountQuery query, EntityContext context);
}
