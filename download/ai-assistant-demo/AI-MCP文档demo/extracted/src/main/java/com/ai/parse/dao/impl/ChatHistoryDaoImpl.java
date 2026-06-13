package com.ai.parse.dao.impl;

import com.ai.parse.dao.ChatHistoryDao;
import com.ai.parse.entity.ChatHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 对话历史DAO实现类
 * 使用JdbcTemplate操作数据库，支持批量插入
 */
@Repository
public class ChatHistoryDaoImpl implements ChatHistoryDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 行映射器，将ResultSet映射为ChatHistory实体
     */
    private final RowMapper<ChatHistory> rowMapper = new RowMapper<ChatHistory>() {
        @Override
        public ChatHistory mapRow(ResultSet rs, int rowNum) throws SQLException {
            ChatHistory history = new ChatHistory();
            history.setId(rs.getLong("id"));
            history.setSessionId(rs.getString("session_id"));
            history.setRole(rs.getString("role"));
            history.setContent(rs.getString("content"));
            history.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return history;
        }
    };

    /**
     * 批量插入对话记录
     * 使用逐条插入方式，确保每条记录都正确写入
     * @param histories 对话历史列表
     * @return 影响行数
     */
    @Override
    public int batchInsert(List<ChatHistory> histories) {
        String sql = "INSERT INTO chat_history (session_id, role, content) VALUES (?, ?, ?)";
        int total = 0;
        for (ChatHistory history : histories) {
            total += jdbcTemplate.update(sql,
                    history.getSessionId(),
                    history.getRole(),
                    history.getContent());
        }
        return total;
    }

    /**
     * 根据会话ID查询对话历史
     * @param sessionId 会话ID
     * @return 对话历史列表
     */
    @Override
    public List<ChatHistory> selectBySessionId(String sessionId) {
        String sql = "SELECT id, session_id, role, content, created_at FROM chat_history WHERE session_id = ? ORDER BY created_at ASC";
        try {
            return jdbcTemplate.query(sql, rowMapper, sessionId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
