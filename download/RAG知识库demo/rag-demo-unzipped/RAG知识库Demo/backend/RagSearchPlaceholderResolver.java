package com.singulo.agentmanager.ai.template.resolver;

import com.singulo.agentmanager.ai.template.PlaceholderContext;
import com.singulo.agentmanager.ai.template.resolver.base.AbstractPlaceholderResolver;
import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dao.ProjectKbMountDao;
import com.singulo.agentmanager.server.dto.ProjectKbMountQuery;
import com.singulo.agentmanager.server.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * RAG检索引导占位符解析器
 * 处理 {rag_search} 占位符
 * 项目挂载了知识库时输出RAG检索引导文本，否则返回空字符串
 */
@Component
public class RagSearchPlaceholderResolver extends AbstractPlaceholderResolver {

    @Autowired
    private ProjectKbMountDao projectKbMountDao;

    @Override
    protected String getPlaceholderKey() {
        return "rag_search";
    }

    @Override
    protected String doResolve(String[] params, PlaceholderContext context) {
        Long projectId = safeGet(context, "projectId", Long.class);
        if (projectId == null) {
            return "";
        }
        try {
            Long userId = safeGet(context, "userId", Long.class);
            User currentUser = safeGet(context, "currentUser", User.class);
            Long tenantId = currentUser != null ? currentUser.getTenantId() : null;
            EntityContext entityContext = EntityContext.of(
                userId != null ? userId : 1L,
                tenantId != null ? tenantId : 1L
            );
            ProjectKbMountQuery query = new ProjectKbMountQuery();
            query.setProjectId(projectId);
            long count = projectKbMountDao.countByQuery(query, entityContext);
            if (count > 0) {
                return "你需要使用process_mcp_request中的get_file_by_rag去搜索，关键词你自己决定，支持输入多个关键词，中间用空格分割，调用时传 \"mode\":\"broad\",必须传project_id ";
            }
        } catch (Exception e) {
            log.error("查询项目知识库挂载失败: projectId={}", projectId, e);
        }
        return "";
    }
}
