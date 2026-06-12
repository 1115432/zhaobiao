package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidProjectDao;
import com.ai.parse.entity.BidProject;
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
 * 投标项目DAO实现类
 * 使用JdbcTemplate操作数据库
 */
@Repository
public class BidProjectDaoImpl implements BidProjectDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<BidProject> rowMapper = new RowMapper<BidProject>() {
        @Override
        public BidProject mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidProject p = new BidProject();
            p.setId(rs.getLong("id"));
            p.setDocId(rs.getLong("doc_id"));
            p.setProjectName(rs.getString("project_name"));
            p.setBudget(rs.getString("budget"));
            p.setPurchaser(rs.getString("purchaser"));
            p.setAgent(rs.getString("agent"));
            p.setDeadline(rs.getString("deadline"));
            p.setDeposit(rs.getString("deposit"));
            p.setQualification(rs.getString("qualification"));
            p.setServicePeriod(rs.getString("service_period"));
            p.setEvalMethod(rs.getString("eval_method"));
            p.setExtData(rs.getString("ext_data"));
            p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return p;
        }
    };

    @Override
    public int insert(BidProject bidProject) {
        String sql = "INSERT INTO bid_project (doc_id, project_name, budget, purchaser, agent, deadline, deposit, qualification, service_period, eval_method, ext_data) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, bidProject.getDocId());
            ps.setString(2, bidProject.getProjectName());
            ps.setString(3, bidProject.getBudget());
            ps.setString(4, bidProject.getPurchaser());
            ps.setString(5, bidProject.getAgent());
            ps.setString(6, bidProject.getDeadline());
            ps.setString(7, bidProject.getDeposit());
            ps.setString(8, bidProject.getQualification());
            ps.setString(9, bidProject.getServicePeriod());
            ps.setString(10, bidProject.getEvalMethod());
            ps.setString(11, bidProject.getExtData());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            bidProject.setId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    @Override
    public int update(BidProject bidProject) {
        String sql = "UPDATE bid_project SET project_name=?, budget=?, purchaser=?, agent=?, deadline=?, deposit=?, qualification=?, service_period=?, eval_method=?, ext_data=? WHERE id=?";
        return jdbcTemplate.update(sql,
                bidProject.getProjectName(),
                bidProject.getBudget(),
                bidProject.getPurchaser(),
                bidProject.getAgent(),
                bidProject.getDeadline(),
                bidProject.getDeposit(),
                bidProject.getQualification(),
                bidProject.getServicePeriod(),
                bidProject.getEvalMethod(),
                bidProject.getExtData(),
                bidProject.getId());
    }

    @Override
    public BidProject selectById(Long id) {
        String sql = "SELECT id, doc_id, project_name, budget, purchaser, agent, deadline, deposit, qualification, service_period, eval_method, ext_data, created_at FROM bid_project WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<BidProject> selectAll() {
        String sql = "SELECT id, doc_id, project_name, budget, purchaser, agent, deadline, deposit, qualification, service_period, eval_method, ext_data, created_at FROM bid_project";
        try {
            return jdbcTemplate.query(sql, rowMapper);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Override
    public List<BidProject> selectPage(int offset, int size) {
        String sql = "SELECT id, doc_id, project_name, budget, purchaser, agent, deadline, deposit, qualification, service_period, eval_method, ext_data, created_at FROM bid_project ORDER BY created_at DESC LIMIT ? OFFSET ?";
        try {
            return jdbcTemplate.query(sql, rowMapper, size, offset);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM bid_project";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            return 0;
        }
    }
}
