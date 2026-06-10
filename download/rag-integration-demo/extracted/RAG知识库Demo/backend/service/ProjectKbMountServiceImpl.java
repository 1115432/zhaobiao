package com.singulo.agentmanager.server.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.common.util.ManagerSnowflakeIdGenerator;
import com.singulo.agentmanager.server.dao.ProjectDao;
import com.singulo.agentmanager.server.dao.ProjectKbMountDao;
import com.singulo.agentmanager.server.dao.RagKbDao;
import com.singulo.agentmanager.server.dto.ProjectKbMountQuery;
import com.singulo.agentmanager.server.dto.RagKbListQuery;
import com.singulo.agentmanager.server.dto.request.ProjectKbMountRequest;
import com.singulo.agentmanager.server.dto.response.ProjectMountedKbResponse;
import com.singulo.agentmanager.server.entity.ProjectKbMount;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;
import com.singulo.agentmanager.server.service.ProjectKbMountService;

/**
 * 项目挂载知识库
 */
@Service
public class ProjectKbMountServiceImpl implements ProjectKbMountService {

    private static final String ATTR_GLOBAL = "global";
    private static final String ATTR_PROJECT = "project";

    @Autowired
    private ProjectDao projectDao;

    @Autowired
    private ProjectKbMountDao projectKbMountDao;

    @Autowired
    private RagKbDao ragKbDao;

    @Autowired
    private ManagerSnowflakeIdGenerator idGenerator;

    @Override
    public List<ProjectMountedKbResponse> listMounted(Long projectId, EntityContext context) {
        if (projectDao.findById(projectId, context) == null) {
            throw new RuntimeException("项目不存在");
        }
        ProjectKbMountQuery q = new ProjectKbMountQuery();
        q.setProjectId(projectId);
        return projectKbMountDao.findByQueryWithRagKb(q, context);
    }

    @Override
    public List<RagKnowledgeBase> listAvailable(Long projectId, EntityContext context) {
        if (projectDao.findById(projectId, context) == null) {
            throw new RuntimeException("项目不存在");
        }
        RagKbListQuery rq = new RagKbListQuery();
        rq.setUserScopeFilter(false);
        return ragKbDao.findByQuery(rq, context);
    }

    @Override
    public Long mount(ProjectKbMountRequest request, EntityContext context) {
        if (request.getProjectId() == null || request.getKbId() == null) {
            throw new RuntimeException("projectId、kbId 不能为空");
        }
        if (projectDao.findById(request.getProjectId(), context) == null) {
            throw new RuntimeException("项目不存在");
        }
        ProjectKbMountQuery cq = new ProjectKbMountQuery();
        cq.setProjectId(request.getProjectId());
        if (projectKbMountDao.countByQuery(cq, context) >= 3) {
            throw new RuntimeException("已达到最大挂载数量（3个）");
        }
        RagKnowledgeBase kb = ragKbDao.findById(request.getKbId(), context);
        if (kb == null) {
            throw new RuntimeException("知识库不存在");
        }
        String attr = kb.getAttr();
        if (attr == null || (!ATTR_GLOBAL.equals(attr) && !ATTR_PROJECT.equals(attr))) {
            throw new RuntimeException("个人知识库不可挂载");
        }
        ProjectKbMountQuery dup = new ProjectKbMountQuery();
        dup.setProjectId(request.getProjectId());
        dup.setKbId(request.getKbId());
        if (projectKbMountDao.countByQuery(dup, context) > 0) {
            throw new RuntimeException("已挂载该知识库");
        }
        ProjectKbMount m = new ProjectKbMount();
        m.setId(idGenerator.nextId());
        m.setProjectId(request.getProjectId());
        m.setKbId(request.getKbId());
        m.setIsValid(1);
        projectKbMountDao.insert(m, context);
        return m.getId();
    }

    @Override
    public boolean unmount(Long mountId, EntityContext context) {
        if (projectKbMountDao.findById(mountId, context) == null) {
            throw new RuntimeException("挂载记录不存在");
        }
        return projectKbMountDao.deleteById(mountId, context) > 0;
    }
}
