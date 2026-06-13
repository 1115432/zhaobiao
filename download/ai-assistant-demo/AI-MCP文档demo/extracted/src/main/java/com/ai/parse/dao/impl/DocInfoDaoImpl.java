package com.ai.parse.dao.impl;

import com.ai.parse.dao.DocInfoDao;
import com.ai.parse.entity.DocInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 文档信息DAO实现类
 * 使用JdbcTemplate操作数据库
 */
@Repository
public class DocInfoDaoImpl implements DocInfoDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 行映射器，将ResultSet映射为DocInfo实体
     */
    private final RowMapper<DocInfo> rowMapper = new RowMapper<DocInfo>() {
        @Override
        public DocInfo mapRow(ResultSet rs, int rowNum) throws SQLException {
            DocInfo doc = new DocInfo();
            doc.setId(rs.getLong("id"));
            doc.setFileName(rs.getString("file_name"));
            doc.setFileSize(rs.getLong("file_size"));
            doc.setContent(rs.getString("content"));
            doc.setUploadPath(rs.getString("upload_path"));
            doc.setPageCount(rs.getInt("page_count"));
            doc.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return doc;
        }
    };

    /**
     * 插入文档信息到数据库
     * @param docInfo 文档信息实体
     * @return 影响行数
     */
    @Override
    public int insert(DocInfo docInfo) {
        String sql = "INSERT INTO doc_info (file_name, file_size, content, upload_path, page_count) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, docInfo.getFileName());
            ps.setLong(2, docInfo.getFileSize());
            ps.setString(3, docInfo.getContent());
            ps.setString(4, docInfo.getUploadPath());
            ps.setInt(5, docInfo.getPageCount() != null ? docInfo.getPageCount() : 0);
            return ps;
        }, keyHolder);
        /* 回写自增主键ID */
        if (keyHolder.getKey() != null) {
            docInfo.setId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    /**
     * 根据ID查询文档信息
     * @param id 文档ID
     * @return 文档信息实体，不存在则返回null
     */
    @Override
    public DocInfo selectById(Long id) {
        String sql = "SELECT id, file_name, file_size, content, upload_path, page_count, created_at FROM doc_info WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, id);
        } catch (Exception e) {
            return null;
        }
    }
}
