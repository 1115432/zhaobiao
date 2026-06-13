package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidEssentialClauseDao;
import com.ai.parse.entity.BidEssentialClause;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 实质性条款DAO实现类
 * 使用JdbcTemplate操作bid_essential_clause表
 * 支持批量插入和按项目ID查询
 */
@Repository
public class BidEssentialClauseDaoImpl implements BidEssentialClauseDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** RowMapper：将ResultSet映射为BidEssentialClause实体 */
    private final RowMapper<BidEssentialClause> rowMapper = new RowMapper<BidEssentialClause>() {
        @Override
        public BidEssentialClause mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidEssentialClause clause = new BidEssentialClause();
            clause.setId(rs.getLong("id"));
            clause.setProjectId(rs.getLong("project_id"));
            clause.setPackageName(rs.getString("package_name"));
            clause.setClauseNo(rs.getString("clause_no"));
            clause.setClauseType(rs.getString("clause_type"));
            clause.setClauseContent(rs.getString("clause_content"));
            clause.setRequireContent(rs.getString("require_content"));
            clause.setSourceChapter(rs.getString("source_chapter"));
            clause.setSourcePage(rs.getString("source_page"));
            clause.setOriginText(rs.getString("origin_text"));
            clause.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return clause;
        }
    };

    /**
     * 批量插入条款
     * 使用JdbcTemplate的batchUpdate提高批量写入性能
     * @param clauses 条款实体列表
     * @return 影响行数
     */
    @Override
    public int batchInsert(List<BidEssentialClause> clauses) {
        if (clauses == null || clauses.isEmpty()) return 0;

        String sql = "INSERT INTO bid_essential_clause (project_id, package_name, clause_no, clause_type, clause_content, require_content, source_chapter, source_page, origin_text) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        /* 构建批量参数 */
        List<Object[]> batchArgs = new ArrayList<>();
        for (BidEssentialClause clause : clauses) {
            batchArgs.add(new Object[]{
                    clause.getProjectId(),
                    clause.getPackageName(),
                    clause.getClauseNo(),
                    clause.getClauseType(),
                    clause.getClauseContent(),
                    clause.getRequireContent(),
                    clause.getSourceChapter(),
                    clause.getSourcePage(),
                    clause.getOriginText()
            });
        }

        int[] results = jdbcTemplate.batchUpdate(sql, batchArgs);
        int totalRows = 0;
        for (int r : results) {
            totalRows += r;
        }
        return totalRows;
    }

    /**
     * 按项目ID查询条款列表
     * 按条款编号排序，保证展示顺序一致
     * @param projectId 项目ID
     * @return 条款列表
     */
    @Override
    public List<BidEssentialClause> selectByProjectId(Long projectId) {
        String sql = "SELECT id, project_id, package_name, clause_no, clause_type, clause_content, require_content, source_chapter, source_page, origin_text, created_at FROM bid_essential_clause WHERE project_id = ? ORDER BY clause_no ASC";
        try {
            return jdbcTemplate.query(sql, rowMapper, projectId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
