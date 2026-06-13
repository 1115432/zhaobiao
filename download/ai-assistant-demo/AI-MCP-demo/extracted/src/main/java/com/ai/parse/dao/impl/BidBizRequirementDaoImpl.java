package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidBizRequirementDao;
import com.ai.parse.entity.BidBizRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商务资质要求DAO实现类
 * 使用JdbcTemplate操作bid_biz_requirement表
 * 支持批量插入和按项目ID查询
 */
@Repository
public class BidBizRequirementDaoImpl implements BidBizRequirementDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** RowMapper：将ResultSet映射为BidBizRequirement实体 */
    private final RowMapper<BidBizRequirement> rowMapper = new RowMapper<BidBizRequirement>() {
        @Override
        public BidBizRequirement mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidBizRequirement req = new BidBizRequirement();
            req.setId(rs.getLong("id"));
            req.setProjectId(rs.getLong("project_id"));
            req.setPackageName(rs.getString("package_name"));
            req.setReqNo(rs.getString("req_no"));
            req.setReqCategory(rs.getString("req_category"));
            req.setReqContent(rs.getString("req_content"));
            req.setLevelDesc(rs.getString("level_desc"));
            req.setRelScoreNo(rs.getString("rel_score_no"));
            req.setSourceChapter(rs.getString("source_chapter"));
            req.setSourcePage(rs.getString("source_page"));
            req.setOriginText(rs.getString("origin_text"));
            req.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return req;
        }
    };

    /**
     * 批量插入商务要求
     * 使用JdbcTemplate的batchUpdate提高批量写入性能
     * @param requirements 商务要求实体列表
     * @return 影响行数
     */
    @Override
    public int batchInsert(List<BidBizRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) return 0;

        String sql = "INSERT INTO bid_biz_requirement (project_id, package_name, req_no, req_category, req_content, level_desc, rel_score_no, source_chapter, source_page, origin_text) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        /* 构建批量参数 */
        List<Object[]> batchArgs = new ArrayList<>();
        for (BidBizRequirement req : requirements) {
            batchArgs.add(new Object[]{
                    req.getProjectId(),
                    req.getPackageName(),
                    req.getReqNo(),
                    req.getReqCategory(),
                    req.getReqContent(),
                    req.getLevelDesc(),
                    req.getRelScoreNo(),
                    req.getSourceChapter(),
                    req.getSourcePage(),
                    req.getOriginText()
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
     * 按项目ID查询商务要求列表
     * 按要求编号排序，保证展示顺序一致
     * @param projectId 项目ID
     * @return 商务要求列表
     */
    @Override
    public List<BidBizRequirement> selectByProjectId(Long projectId) {
        String sql = "SELECT id, project_id, package_name, req_no, req_category, req_content, level_desc, rel_score_no, source_chapter, source_page, origin_text, created_at FROM bid_biz_requirement WHERE project_id = ? ORDER BY req_no ASC";
        try {
            return jdbcTemplate.query(sql, rowMapper, projectId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
