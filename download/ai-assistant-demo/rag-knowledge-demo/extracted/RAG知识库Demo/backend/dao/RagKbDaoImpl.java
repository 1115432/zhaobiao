package com.singulo.agentmanager.server.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dao.RagKbDao;
import com.singulo.agentmanager.server.dto.RagKbListQuery;
import com.singulo.agentmanager.server.entity.RagCapacity;
import com.singulo.agentmanager.server.entity.RagKnowledgeBase;

/**
 * RAG知识库DAO实现类
 */
@Repository
public class RagKbDaoImpl implements RagKbDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL =
        "INSERT INTO rag_knowledge_base (id, name, description, icon, icon_color, file_count, total_size, " +
        "vector_count, is_global, attr, is_valid, create_user, create_time, update_user, update_time, tenant_id, " +
        "collection_name, embedding_dimension, index_type, metric_type) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, NOW(), ?, NOW(), ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
        "UPDATE rag_knowledge_base SET name = ?, description = ?, icon = ?, icon_color = ?, " +
        "file_count = ?, total_size = ?, vector_count = ?, is_global = ?, attr = ?, " +
        "update_user = ?, update_time = NOW(), collection_name = ?, embedding_dimension = ?, " +
        "index_type = ?, metric_type = ? " +
        "WHERE id = ? AND is_valid = 1 AND tenant_id = ?";

    private static final String BASE_SELECT =
        "SELECT * FROM rag_knowledge_base WHERE is_valid = 1 AND tenant_id = ?";

    @Override
    public int insert(RagKnowledgeBase entity, EntityContext context) {
        return jdbcTemplate.update(INSERT_SQL,
            entity.getId(),
            entity.getName(),
            entity.getDescription(),
            entity.getIcon() != null ? entity.getIcon() : "\uD83D\uDCDA",
            entity.getIconColor() != null ? entity.getIconColor() : "blue",
            entity.getFileCount() != null ? entity.getFileCount() : 0,
            entity.getTotalSize() != null ? entity.getTotalSize() : 0L,
            entity.getVectorCount() != null ? entity.getVectorCount() : 0,
            entity.getIsGlobal() != null ? entity.getIsGlobal() : 0,
            entity.getAttr() != null ? entity.getAttr() : "personal",
            context.getUserId(),
            context.getUserId(),
            context.getTenantId(),
            entity.getCollectionName(),
            entity.getEmbeddingDimension() != null ? entity.getEmbeddingDimension() : 1024,
            entity.getIndexType() != null ? entity.getIndexType() : "IVF_FLAT",
            entity.getMetricType() != null ? entity.getMetricType() : "COSINE"
        );
    }

    @Override
    public int update(RagKnowledgeBase entity, EntityContext context) {
        return jdbcTemplate.update(UPDATE_SQL,
            entity.getName(),
            entity.getDescription(),
            entity.getIcon(),
            entity.getIconColor(),
            entity.getFileCount(),
            entity.getTotalSize(),
            entity.getVectorCount(),
            entity.getIsGlobal(),
            entity.getAttr() != null ? entity.getAttr() : "personal",
            context.getUserId(),
            entity.getCollectionName(),
            entity.getEmbeddingDimension(),
            entity.getIndexType(),
            entity.getMetricType(),
            entity.getId(),
            context.getTenantId()
        );
    }

    @Override
    public int softDelete(Long id, EntityContext context) {
        String sql = "UPDATE rag_knowledge_base SET is_valid = 0, update_user = ?, update_time = NOW() " +
                     "WHERE id = ? AND is_valid = 1 AND tenant_id = ?";
        return jdbcTemplate.update(sql, context.getUserId(), id, context.getTenantId());
    }

    @Override
    public RagKnowledgeBase findById(Long id, EntityContext context) {
        String sql = BASE_SELECT + " AND id = ?";
        List<RagKnowledgeBase> results = jdbcTemplate.query(sql, new RagKnowledgeBaseRowMapper(),
            context.getTenantId(), id);
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<RagKnowledgeBase> findByUserAndTenant(EntityContext context) {
        RagKbListQuery q = new RagKbListQuery();
        q.setUserScopeFilter(true);
        return findByQuery(q, context);
    }

    @Override
    public List<RagKnowledgeBase> findByQuery(RagKbListQuery query, EntityContext context) {
        if (query == null) {
            query = new RagKbListQuery();
        }
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM rag_knowledge_base WHERE is_valid = 1 AND tenant_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(context.getTenantId());
        if (query.isUserScopeFilter()) {
            sql.append(" AND (create_user = ? OR is_global = 1) ");
            params.add(context.getUserId());
        } else {
            sql.append(" AND attr IN ('global','project') ");
        }
        if (query.getAttrEqual() != null && !query.getAttrEqual().isEmpty()) {
            sql.append(" AND attr = ? ");
            params.add(query.getAttrEqual());
        }
        if (query.getAttrIn() != null && !query.getAttrIn().isEmpty()) {
            sql.append(" AND attr IN (");
            for (int i = 0; i < query.getAttrIn().size(); i++) {
                sql.append(i > 0 ? ",?" : "?");
            }
            sql.append(") ");
            params.addAll(query.getAttrIn());
        }
        sql.append(" ORDER BY create_time DESC, id DESC");
        return jdbcTemplate.query(sql.toString(), new RagKnowledgeBaseRowMapper(), params.toArray());
    }

    @Override
    public RagCapacity findCapacity(String ownerType, Long ownerId, EntityContext context) {
        String sql = "SELECT * FROM rag_capacity WHERE is_valid = 1 AND owner_type = ? AND owner_id = ? AND tenant_id = ?";
        List<RagCapacity> results = jdbcTemplate.query(sql, new RagCapacityRowMapper(),
            ownerType, ownerId, context.getTenantId());
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public int insertCapacity(RagCapacity entity, EntityContext context) {
        String sql = "INSERT INTO rag_capacity (id, owner_type, owner_id, total_capacity, used_capacity, " +
                     "is_valid, create_user, create_time, update_user, update_time, tenant_id) " +
                     "VALUES (?, ?, ?, ?, ?, 1, ?, NOW(), ?, NOW(), ?)";
        return jdbcTemplate.update(sql,
            entity.getId(),
            entity.getOwnerType(),
            entity.getOwnerId(),
            entity.getTotalCapacity() != null ? entity.getTotalCapacity() : 104857600L,
            entity.getUsedCapacity() != null ? entity.getUsedCapacity() : 0L,
            context.getUserId(),
            context.getUserId(),
            context.getTenantId()
        );
    }

    @Override
    public int updateUsedCapacity(String ownerType, Long ownerId, long delta, EntityContext context) {
        String sql = "UPDATE rag_capacity SET used_capacity = used_capacity + ?, update_user = ?, update_time = NOW() " +
                     "WHERE owner_type = ? AND owner_id = ? AND is_valid = 1 AND tenant_id = ?";
        return jdbcTemplate.update(sql, delta, context.getUserId(), ownerType, ownerId, context.getTenantId());
    }

    private static class RagKnowledgeBaseRowMapper implements RowMapper<RagKnowledgeBase> {
        @Override
        public RagKnowledgeBase mapRow(ResultSet rs, int rowNum) throws SQLException {
            RagKnowledgeBase entity = new RagKnowledgeBase();
            entity.setId(rs.getLong("id"));
            entity.setName(rs.getString("name"));
            entity.setDescription(rs.getString("description"));
            entity.setIcon(rs.getString("icon"));
            entity.setIconColor(rs.getString("icon_color"));
            entity.setFileCount(rs.getInt("file_count"));
            entity.setTotalSize(rs.getLong("total_size"));
            entity.setVectorCount(rs.getInt("vector_count"));
            entity.setIsGlobal(rs.getInt("is_global"));
            entity.setAttr(rs.getString("attr"));
            entity.setIsValid(rs.getInt("is_valid"));
            entity.setCreateUser(rs.getLong("create_user"));
            entity.setCreateTime(rs.getTimestamp("create_time"));
            entity.setUpdateUser(rs.getObject("update_user") != null ? rs.getLong("update_user") : null);
            entity.setUpdateTime(rs.getTimestamp("update_time"));
            entity.setTenantId(rs.getLong("tenant_id"));
            entity.setCollectionName(rs.getString("collection_name"));
            entity.setEmbeddingDimension(rs.getObject("embedding_dimension") != null ? rs.getInt("embedding_dimension") : null);
            entity.setIndexType(rs.getString("index_type"));
            entity.setMetricType(rs.getString("metric_type"));
            return entity;
        }
    }

    private static class RagCapacityRowMapper implements RowMapper<RagCapacity> {
        @Override
        public RagCapacity mapRow(ResultSet rs, int rowNum) throws SQLException {
            RagCapacity entity = new RagCapacity();
            entity.setId(rs.getLong("id"));
            entity.setOwnerType(rs.getString("owner_type"));
            entity.setOwnerId(rs.getLong("owner_id"));
            entity.setTotalCapacity(rs.getLong("total_capacity"));
            entity.setUsedCapacity(rs.getLong("used_capacity"));
            entity.setIsValid(rs.getInt("is_valid"));
            entity.setCreateUser(rs.getLong("create_user"));
            entity.setCreateTime(rs.getTimestamp("create_time"));
            entity.setUpdateUser(rs.getObject("update_user") != null ? rs.getLong("update_user") : null);
            entity.setUpdateTime(rs.getTimestamp("update_time"));
            entity.setTenantId(rs.getLong("tenant_id"));
            return entity;
        }
    }
}
