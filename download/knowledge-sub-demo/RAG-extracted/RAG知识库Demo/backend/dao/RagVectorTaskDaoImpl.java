package com.singulo.agentmanager.server.dao.impl;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.singulo.agentmanager.common.context.EntityContext;
import com.singulo.agentmanager.server.dao.RagVectorTaskDao;
import com.singulo.agentmanager.server.entity.RagVectorTask;

/**
 * RAG向量任务数据访问实现
 */
@Repository
public class RagVectorTaskDaoImpl implements RagVectorTaskDao {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public RagVectorTaskDaoImpl(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public int insert(RagVectorTask entity, EntityContext context) {
        String sql = "INSERT INTO rag_vector_task (id, kb_id, file_id, task_type, status, retry_count, error_message, result_data, is_valid, create_user, create_time, update_user, update_time, tenant_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, NOW(), ?)";
        return jdbcTemplate.update(sql, entity.getId(), entity.getKbId(), entity.getFileId(), entity.getTaskType(), entity.getStatus(), entity.getRetryCount(), entity.getErrorMessage(), entity.getResultData(), entity.getIsValid(), entity.getCreateUser(), entity.getUpdateUser(), entity.getTenantId());
    }

    @Override
    public int update(RagVectorTask entity, EntityContext context) {
        String sql = "UPDATE rag_vector_task SET kb_id = ?, file_id = ?, task_type = ?, status = ?, retry_count = ?, error_message = ?, result_data = ?, is_valid = ?, update_user = ?, update_time = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, entity.getKbId(), entity.getFileId(), entity.getTaskType(), entity.getStatus(), entity.getRetryCount(), entity.getErrorMessage(), entity.getResultData(), entity.getIsValid(), entity.getUpdateUser(), entity.getId());
    }

    @Override
    public int softDelete(Long id, EntityContext context) {
        String sql = "UPDATE rag_vector_task SET is_valid = 0, update_user = ?, update_time = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, context.getUserId(), id);
    }

    @Override
    public RagVectorTask findById(Long id, EntityContext context) {
        String sql = "SELECT * FROM rag_vector_task WHERE id = ? AND is_valid = 1";
        List<RagVectorTask> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RagVectorTask.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<RagVectorTask> findByKbId(Long kbId, EntityContext context) {
        String sql = "SELECT * FROM rag_vector_task WHERE kb_id = ? AND is_valid = 1 ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RagVectorTask.class), kbId);
    }

    @Override
    public List<RagVectorTask> findByFileId(Long fileId, EntityContext context) {
        String sql = "SELECT * FROM rag_vector_task WHERE file_id = ? AND is_valid = 1 ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(RagVectorTask.class), fileId);
    }

    @Override
    public int updateStatus(Long id, Integer status, EntityContext context) {
        String sql = "UPDATE rag_vector_task SET status = ?, update_user = ?, update_time = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, status, context.getUserId(), id);
    }
}
