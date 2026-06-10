package com.singulo.agentmanager.server.service;

import java.util.List;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dto.request.ProjectKbMountRequest;
import com.singulo.agentmanager.server.dto.response.ProjectMountedKbResponse;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;

/**
 * 项目挂载知识库
 */
public interface ProjectKbMountService {

    List<ProjectMountedKbResponse> listMounted(Long projectId, EntityContext context);

    List<RagKnowledgeBase> listAvailable(Long projectId, EntityContext context);

    Long mount(ProjectKbMountRequest request, EntityContext context);

    boolean unmount(Long mountId, EntityContext context);
}
