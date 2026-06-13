package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidScoreRuleDao;
import com.ai.parse.entity.BidScoreRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商务评分细则DAO实现类
 * 使用JdbcTemplate操作bid_score_rule表
 * 支持批量插入和按项目ID查询
 */
@Repository
public class BidScoreRuleDaoImpl implements BidScoreRuleDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** RowMapper：将ResultSet映射为BidScoreRule实体 */
    private final RowMapper<BidScoreRule> rowMapper = new RowMapper<BidScoreRule>() {
        @Override
        public BidScoreRule mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidScoreRule rule = new BidScoreRule();
            rule.setId(rs.getLong("id"));
            rule.setProjectId(rs.getLong("project_id"));
            rule.setPackageName(rs.getString("package_name"));
            rule.setScoreNo(rs.getString("score_no"));
            rule.setScoreFactor(rs.getString("score_factor"));
            rule.setScoreContent(rs.getString("score_content"));
            rule.setScoreValue(rs.getObject("score_value") != null ? rs.getInt("score_value") : null);
            rule.setRelBizNo(rs.getString("rel_biz_no"));
            rule.setRelPersonNo(rs.getString("rel_person_no"));
            rule.setRelPerfNo(rs.getString("rel_perf_no"));
            rule.setSourceChapter(rs.getString("source_chapter"));
            rule.setSourcePage(rs.getString("source_page"));
            rule.setOriginText(rs.getString("origin_text"));
            rule.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return rule;
        }
    };

    /**
     * 批量插入评分项
     * 使用JdbcTemplate的batchUpdate提高批量写入性能
     * @param scoreRules 评分细则实体列表
     * @return 影响行数
     */
    @Override
    public int batchInsert(List<BidScoreRule> scoreRules) {
        if (scoreRules == null || scoreRules.isEmpty()) return 0;

        String sql = "INSERT INTO bid_score_rule (project_id, package_name, score_no, score_factor, score_content, score_value, rel_biz_no, rel_person_no, rel_perf_no, source_chapter, source_page, origin_text) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        /* 构建批量参数 */
        List<Object[]> batchArgs = new ArrayList<>();
        for (BidScoreRule rule : scoreRules) {
            batchArgs.add(new Object[]{
                    rule.getProjectId(),
                    rule.getPackageName(),
                    rule.getScoreNo(),
                    rule.getScoreFactor(),
                    rule.getScoreContent(),
                    rule.getScoreValue(),
                    rule.getRelBizNo(),
                    rule.getRelPersonNo(),
                    rule.getRelPerfNo(),
                    rule.getSourceChapter(),
                    rule.getSourcePage(),
                    rule.getOriginText()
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
     * 按项目ID查询评分列表
     * 按评分项编号排序，保证展示顺序一致
     * @param projectId 项目ID
     * @return 评分细则列表
     */
    @Override
    public List<BidScoreRule> selectByProjectId(Long projectId) {
        String sql = "SELECT id, project_id, package_name, score_no, score_factor, score_content, score_value, rel_biz_no, rel_person_no, rel_perf_no, source_chapter, source_page, origin_text, created_at FROM bid_score_rule WHERE project_id = ? ORDER BY score_no ASC";
        try {
            return jdbcTemplate.query(sql, rowMapper, projectId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
