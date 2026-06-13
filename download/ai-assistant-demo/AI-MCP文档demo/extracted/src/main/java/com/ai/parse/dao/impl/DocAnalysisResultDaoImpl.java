package com.ai.parse.dao.impl;

import com.ai.parse.dao.DocAnalysisResultDao;
import com.ai.parse.entity.DocAnalysisResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 分析结果DAO实现类
 * 使用JdbcTemplate操作数据库，支持批量插入
 */
@Repository
public class DocAnalysisResultDaoImpl implements DocAnalysisResultDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 行映射器，将ResultSet映射为DocAnalysisResult实体
     */
    private final RowMapper<DocAnalysisResult> rowMapper = new RowMapper<DocAnalysisResult>() {
        @Override
        public DocAnalysisResult mapRow(ResultSet rs, int rowNum) throws SQLException {
            DocAnalysisResult result = new DocAnalysisResult();
            result.setId(rs.getLong("id"));
            result.setDocId(rs.getLong("doc_id"));
            result.setCategory(rs.getString("category"));
            result.setContent(rs.getString("content"));
            result.setConfidence(rs.getString("confidence"));
            result.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return result;
        }
    };

    /**
     * 批量插入分析结果
     * 使用逐条插入方式，确保每条记录都正确写入
     * @param results 分析结果列表
     * @return 影响行数
     */
    @Override
    public int batchInsert(List<DocAnalysisResult> results) {
        String sql = "INSERT INTO doc_analysis_result (doc_id, category, content, confidence) VALUES (?, ?, ?, ?)";
        int total = 0;
        for (DocAnalysisResult result : results) {
            total += jdbcTemplate.update(sql,
                    result.getDocId(),
                    result.getCategory(),
                    result.getContent(),
                    result.getConfidence());
        }
        return total;
    }

    /**
     * 根据文档ID查询分析结果
     * @param docId 文档ID
     * @return 分析结果列表
     */
    @Override
    public List<DocAnalysisResult> selectByDocId(Long docId) {
        String sql = "SELECT id, doc_id, category, content, confidence, created_at FROM doc_analysis_result WHERE doc_id = ?";
        try {
            return jdbcTemplate.query(sql, rowMapper, docId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
