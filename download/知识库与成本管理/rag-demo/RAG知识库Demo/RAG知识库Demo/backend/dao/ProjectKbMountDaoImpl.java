package com.singulo.agentmanager.server.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dao.ProjectKbMountDao;
import com.singulo.agentmanager.server.dto.ProjectKbMountQuery;
import com.singulo.agentmanager.server.dto.response.ProjectMountedKbResponse;
import com.singulo.agentmanager.server.entity.ProjectKbMount;

/**
 * 项目知识库挂载 DAO 实现
 * 遵循 DAO 层编码规范：统一 Query 条件拼接；JOIN 使用表别名独立方法。
 */
@Repository
public class ProjectKbMountDaoImpl implements ProjectKbMountDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL =
        "INSERT INTO project_knowledge_base_mount (id, project_id, kb_id, is_valid, create_user, create_time, "
        + "update_user, update_time, tenant_id) VALUES (?, ?, ?, ?, ?, NOW(), ?, NOW(), ?)";

    private static final String UPDATE_SQL =
        "UPDATE project_knowledge_base_mount SET project_id = ?, kb_id = ?, is_valid = ?, "
        + "update_user = ?, update_time = NOW() WHERE id = ? AND tenant_id = ?";

    private static final String BASE_SELECT =
        "SELECT * FROM project_knowledge_base_mount WHERE is_valid = 1 AND tenant_id = ?";

    @Override
    public int insert(ProjectKbMount entity, EntityContext context) {
        return jdbcTemplate.update(INSERT_SQL,
            entity.getId(),
            entity.getProjectId(),
            entity.getKbId(),
            entity.getIsValid() != null ? entity.getIsValid() : 1,
            context.getUserId(),
            context.getUserId(),
            context.getTenantId()
        );
    }

    @Override
    public int update(ProjectKbMount entity, EntityContext context) {
        return jdbcTemplate.update(UPDATE_SQL,
            entity.getProjectId(),
            entity.getKbId(),
            entity.getIsValid(),
            context.getUserId(),
            entity.getId(),
            context.getTenantId()
        );
    }

    @Override
    public int deleteById(Long id, EntityContext context) {
        String sql = "UPDATE project_knowledge_base_mount SET is_valid = 0, update_user = ?, update_time = NOW() "
            + "WHERE id = ? AND is_valid = 1 AND tenant_id = ?";
        return jdbcTemplate.update(sql, context.getUserId(), id, context.getTenantId());
    }

    @Override
    public ProjectKbMount findById(Long id, EntityContext context) {
        String sql = BASE_SELECT + " AND id = ?";
        List<ProjectKbMount> list = jdbcTemplate.query(sql, new ProjectKbMountRowMapper(),
            context.getTenantId(), id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<ProjectKbMount> findByQuery(ProjectKbMountQuery query, EntityContext context) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<Object> params = new ArrayList<>();
        params.add(context.getTenantId());
        appendQueryConditions(sql, params, query);
        sql.append(" ORDER BY create_time DESC, id DESC");
        if (query.getSize() > 0) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(query.getSize());
            params.add(query.getOffset());
        }
        return jdbcTemplate.query(sql.toString(), new ProjectKbMountRowMapper(), params.toArray());
    }

    @Override
    public long countByQuery(ProjectKbMountQuery query, EntityContext context) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM project_knowledge_base_mount WHERE is_valid = 1 AND tenant_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(context.getTenantId());
        appendQueryConditions(sql, params, query);
        Long n = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return n == null ? 0L : n;
    }

    @Override
    public List<ProjectMountedKbResponse> findByQueryWithRagKb(ProjectKbMountQuery query, EntityContext context) {
        if (query.getProjectId() == null) {
            return Collections.emptyList();
        }
        StringBuilder sql = new StringBuilder(
            "SELECT m.id AS mount_id, k.id AS kb_id, k.name, k.description, k.icon, k.icon_color, "
            + "k.attr, k.file_count, k.vector_count "
            + "FROM project_knowledge_base_mount m "
            + "INNER JOIN rag_knowledge_base k ON m.kb_id = k.id AND k.is_valid = 1 "
            + "WHERE m.is_valid = 1 AND m.tenant_id = ? AND m.project_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(context.getTenantId());
        params.add(query.getProjectId());
        sql.append(" ORDER BY m.create_time DESC, m.id DESC");
        if (query.getSize() > 0) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(query.getSize());
            params.add(query.getOffset());
        }
        return jdbcTemplate.query(sql.toString(), new ProjectMountedRowMapper(), params.toArray());
    }

    private void appendQueryConditions(StringBuilder sql, List<Object> params, ProjectKbMountQuery query) {
        if (query.getId() != null) {
            sql.append(" AND id = ?");
            params.add(query.getId());
        }
        if (query.getProjectId() != null) {
            sql.append(" AND project_id = ?");
            params.add(query.getProjectId());
        }
        if (query.getKbId() != null) {
            sql.append(" AND kb_id = ?");
            params.add(query.getKbId());
        }
    }

    private static class ProjectKbMountRowMapper implements RowMapper<ProjectKbMount> {
        @Override
        public ProjectKbMount mapRow(ResultSet rs, int rowNum) throws SQLException {
            ProjectKbMount e = new ProjectKbMount();
            e.setId(rs.getLong("id"));
            e.setProjectId(rs.getLong("project_id"));
            e.setKbId(rs.getLong("kb_id"));
            e.setIsValid(rs.getInt("is_valid"));
            e.setCreateUser(rs.getLong("create_user"));
            e.setCreateTime(rs.getTimestamp("create_time"));
            e.setUpdateUser(rs.getObject("update_user") != null ? rs.getLong("update_user") : null);
            e.setUpdateTime(rs.getTimestamp("update_time"));
            e.setTenantId(rs.getLong("tenant_id"));
            return e;
        }
    }

    private static class ProjectMountedRowMapper implements RowMapper<ProjectMountedKbResponse> {
        @Override
        public ProjectMountedKbResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
            ProjectMountedKbResponse r = new ProjectMountedKbResponse();
            r.setMountId(rs.getLong("mount_id"));
            r.setId(rs.getLong("kb_id"));
            r.setName(rs.getString("name"));
            r.setDescription(rs.getString("description"));
            r.setIcon(rs.getString("icon"));
            r.setIconColor(rs.getString("icon_color"));
            r.setAttr(rs.getString("attr"));
            r.setFileCount(rs.getInt("file_count"));
            r.setVectorCount(rs.getInt("vector_count"));
            return r;
        }
    }
}
