package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidPackageDao;
import com.ai.parse.entity.BidPackage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 投标包DAO实现类
 * 使用JdbcTemplate操作数据库
 */
@Repository
public class BidPackageDaoImpl implements BidPackageDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<BidPackage> rowMapper = new RowMapper<BidPackage>() {
        @Override
        public BidPackage mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidPackage p = new BidPackage();
            p.setId(rs.getLong("id"));
            p.setProjectId(rs.getLong("project_id"));
            p.setPackageName(rs.getString("package_name"));
            p.setPackageBudget(rs.getString("package_budget"));
            p.setServiceContent(rs.getString("service_content"));
            p.setExtData(rs.getString("ext_data"));
            p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return p;
        }
    };

    @Override
    public int insert(BidPackage bidPackage) {
        String sql = "INSERT INTO bid_package (project_id, package_name, package_budget, service_content, ext_data) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, bidPackage.getProjectId());
            ps.setString(2, bidPackage.getPackageName());
            ps.setString(3, bidPackage.getPackageBudget());
            ps.setString(4, bidPackage.getServiceContent());
            ps.setString(5, bidPackage.getExtData());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            bidPackage.setId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    @Override
    public int deleteByProjectId(Long projectId) {
        String sql = "DELETE FROM bid_package WHERE project_id = ?";
        return jdbcTemplate.update(sql, projectId);
    }

    @Override
    public List<BidPackage> selectByProjectId(Long projectId) {
        String sql = "SELECT id, project_id, package_name, package_budget, service_content, ext_data, created_at FROM bid_package WHERE project_id = ?";
        try {
            return jdbcTemplate.query(sql, rowMapper, projectId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
