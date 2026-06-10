package com.singulo.agentmanager.server.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dao.RagFileDao;
import com.singulo.agentmanager.server.dto.RagFileQuery;
import com.singulo.agentmanager.server.entity.RagKnowledgeFile;

/**
 * RAG知识库文件DAO实现类
 */
@Repository
public class RagFileDaoImpl implements RagFileDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL =
        "INSERT INTO rag_knowledge_file (id, kb_id, file_name, file_type, file_size, minio_path, " +
        "parse_status, parse_error, vector_count, is_valid, create_user, create_time, update_user, update_time, tenant_id, " +
        "vector_status, vector_error, chunks) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, NOW(), ?, NOW(), ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
        "UPDATE rag_knowledge_file SET kb_id = ?, file_name = ?, file_type = ?, file_size = ?, minio_path = ?, " +
        "parse_status = ?, parse_error = ?, vector_count = ?, vector_status = ?, vector_error = ?, chunks = ?, " +
        "update_user = ?, update_time = NOW() " +
        "WHERE id = ? AND is_valid = 1 AND tenant_id = ?";

    private static final String BASE_SELECT = "SELECT * FROM rag_knowledge_file WHERE is_valid = 1 AND tenant_id = ?";

    @Override
    public int insert(RagKnowledgeFile entity, EntityContext context) {
        return jdbcTemplate.update(INSERT_SQL,
            entity.getId(),
            entity.getKbId(),
            entity.getFileName(),
            entity.getFileType(),
            entity.getFileSize(),
            entity.getMinioPath(),
            entity.getParseStatus() != null ? entity.getParseStatus() : 1,
            entity.getParseError(),
            entity.getVectorCount() != null ? entity.getVectorCount() : 0,
            context.getUserId(),
            context.getUserId(),
            context.getTenantId(),
            entity.getVectorStatus() != null ? entity.getVectorStatus() : 1,
            entity.getVectorError(),
            entity.getChunks()
        );
    }

    @Override
    public int update(RagKnowledgeFile entity, EntityContext context) {
        return jdbcTemplate.update(UPDATE_SQL,
            entity.getKbId(),
            entity.getFileName(),
            entity.getFileType(),
            entity.getFileSize(),
            entity.getMinioPath(),
            entity.getParseStatus(),
            entity.getParseError(),
            entity.getVectorCount(),
            entity.getVectorStatus(),
            entity.getVectorError(),
            entity.getChunks(),
            context.getUserId(),
            entity.getId(),
            context.getTenantId()
        );
    }

    @Override
    public int deleteById(Long id, EntityContext context) {
        String sql = "UPDATE rag_knowledge_file SET is_valid = 0, update_user = ?, update_time = NOW() " +
                     "WHERE id = ? AND is_valid = 1 AND tenant_id = ?";
        return jdbcTemplate.update(sql, context.getUserId(), id, context.getTenantId());
    }

    @Override
    public RagKnowledgeFile findById(Long id, EntityContext context) {
        String sql = BASE_SELECT + " AND id = ?";
        List<RagKnowledgeFile> results = jdbcTemplate.query(sql, new RagKnowledgeFileRowMapper(),
            context.getTenantId(), id);
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<RagKnowledgeFile> findByQuery(RagFileQuery query, EntityContext context) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<Object> params = new ArrayList<>();
        params.add(context.getTenantId());

        if (query.getKbId() != null) {
            sql.append(" AND kb_id = ?");
            params.add(query.getKbId());
        }
        if (StringUtils.hasText(query.getFileName())) {
            sql.append(" AND file_name LIKE ?");
            params.add("%" + query.getFileName() + "%");
        }
        if (query.getParseStatus() != null) {
            sql.append(" AND parse_status = ?");
            params.add(query.getParseStatus());
        }
        if (query.getVectorStatus() != null) {
            sql.append(" AND vector_status = ?");
            params.add(query.getVectorStatus());
        }

        sql.append(" ORDER BY create_time DESC LIMIT ? OFFSET ?");
        params.add(query.getSize());
        params.add(query.getOffset());

        return jdbcTemplate.query(sql.toString(), new RagKnowledgeFileRowMapper(), params.toArray());
    }

    @Override
    public int batchDeleteByKbId(Long kbId, EntityContext context) {
        String sql = "UPDATE rag_knowledge_file SET is_valid = 0, update_user = ?, update_time = NOW() " +
                     "WHERE kb_id = ? AND is_valid = 1 AND tenant_id = ?";
        return jdbcTemplate.update(sql, context.getUserId(), kbId, context.getTenantId());
    }

    private static class RagKnowledgeFileRowMapper implements RowMapper<RagKnowledgeFile> {
        @Override
        public RagKnowledgeFile mapRow(ResultSet rs, int rowNum) throws SQLException {
            RagKnowledgeFile entity = new RagKnowledgeFile();
            entity.setId(rs.getLong("id"));
            entity.setKbId(rs.getLong("kb_id"));
            entity.setFileName(rs.getString("file_name"));
            entity.setFileType(rs.getString("file_type"));
            entity.setFileSize(rs.getLong("file_size"));
            entity.setMinioPath(rs.getString("minio_path"));
            entity.setParseStatus(rs.getInt("parse_status"));
            entity.setParseError(rs.getString("parse_error"));
            entity.setVectorCount(rs.getInt("vector_count"));
            entity.setIsValid(rs.getInt("is_valid"));
            entity.setCreateUser(rs.getLong("create_user"));
            entity.setCreateTime(rs.getTimestamp("create_time"));
            entity.setUpdateUser(rs.getObject("update_user") != null ? rs.getLong("update_user") : null);
            entity.setUpdateTime(rs.getTimestamp("update_time"));
            entity.setTenantId(rs.getLong("tenant_id"));
            entity.setVectorStatus(rs.getObject("vector_status") != null ? rs.getInt("vector_status") : null);
            entity.setVectorError(rs.getString("vector_error"));
            entity.setChunks(rs.getString("chunks"));
            return entity;
        }
    }
}
