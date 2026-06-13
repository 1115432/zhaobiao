package com.ai.parse.dao.impl;

import com.ai.parse.dao.BidBasicInfoDao;
import com.ai.parse.entity.BidBasicInfo;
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
 * 招标基础关键信息DAO实现类
 * 使用JdbcTemplate操作bid_basic_info表
 * 支持插入、更新（追加合并）和按项目ID查询
 */
@Repository
public class BidBasicInfoDaoImpl implements BidBasicInfoDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** RowMapper：将ResultSet映射为BidBasicInfo实体 */
    private final RowMapper<BidBasicInfo> rowMapper = new RowMapper<BidBasicInfo>() {
        @Override
        public BidBasicInfo mapRow(ResultSet rs, int rowNum) throws SQLException {
            BidBasicInfo info = new BidBasicInfo();
            info.setId(rs.getLong("id"));
            info.setProjectId(rs.getLong("project_id"));
            info.setProjectName(rs.getString("project_name"));
            info.setPurchaser(rs.getString("purchaser"));
            info.setAgent(rs.getString("agent"));
            info.setSignupTime(rs.getString("signup_time"));
            info.setOpenTime(rs.getString("open_time"));
            info.setBudget(rs.getString("budget"));
            info.setPeriod(rs.getString("period"));
            info.setPayMethod(rs.getString("pay_method"));
            info.setProjectScope(rs.getString("project_scope"));
            info.setSourceProjectName(rs.getString("source_project_name"));
            info.setSourceBudget(rs.getString("source_budget"));
            info.setSourcePayMethod(rs.getString("source_pay_method"));
            info.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return info;
        }
    };

    /**
     * 插入基础信息
     * 自增主键回填到实体的id字段
     * @param bidBasicInfo 基础信息实体
     * @return 影响行数
     */
    @Override
    public int insert(BidBasicInfo bidBasicInfo) {
        String sql = "INSERT INTO bid_basic_info (project_id, project_name, purchaser, agent, signup_time, open_time, budget, period, pay_method, project_scope, source_project_name, source_budget, source_pay_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, bidBasicInfo.getProjectId());
            ps.setString(2, bidBasicInfo.getProjectName());
            ps.setString(3, bidBasicInfo.getPurchaser());
            ps.setString(4, bidBasicInfo.getAgent());
            ps.setString(5, bidBasicInfo.getSignupTime());
            ps.setString(6, bidBasicInfo.getOpenTime());
            ps.setString(7, bidBasicInfo.getBudget());
            ps.setString(8, bidBasicInfo.getPeriod());
            ps.setString(9, bidBasicInfo.getPayMethod());
            ps.setString(10, bidBasicInfo.getProjectScope());
            ps.setString(11, bidBasicInfo.getSourceProjectName());
            ps.setString(12, bidBasicInfo.getSourceBudget());
            ps.setString(13, bidBasicInfo.getSourcePayMethod());
            return ps;
        }, keyHolder);
        /* 回填自增主键 */
        if (keyHolder.getKey() != null) {
            bidBasicInfo.setId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    /**
     * 更新基础信息（追加合并用）
     * 仅更新非空字段，保留已有数据不被覆盖
     * @param bidBasicInfo 基础信息实体
     * @return 影响行数
     */
    @Override
    public int update(BidBasicInfo bidBasicInfo) {
        String sql = "UPDATE bid_basic_info SET project_name=IFNULL(?,project_name), purchaser=IFNULL(?,purchaser), agent=IFNULL(?,agent), signup_time=IFNULL(?,signup_time), open_time=IFNULL(?,open_time), budget=IFNULL(?,budget), period=IFNULL(?,period), pay_method=IFNULL(?,pay_method), project_scope=IFNULL(?,project_scope), source_project_name=IFNULL(?,source_project_name), source_budget=IFNULL(?,source_budget), source_pay_method=IFNULL(?,source_pay_method) WHERE project_id=?";
        return jdbcTemplate.update(sql,
                bidBasicInfo.getProjectName(),
                bidBasicInfo.getPurchaser(),
                bidBasicInfo.getAgent(),
                bidBasicInfo.getSignupTime(),
                bidBasicInfo.getOpenTime(),
                bidBasicInfo.getBudget(),
                bidBasicInfo.getPeriod(),
                bidBasicInfo.getPayMethod(),
                bidBasicInfo.getProjectScope(),
                bidBasicInfo.getSourceProjectName(),
                bidBasicInfo.getSourceBudget(),
                bidBasicInfo.getSourcePayMethod(),
                bidBasicInfo.getProjectId());
    }

    /**
     * 按项目ID查询基础信息
     * @param projectId 项目ID
     * @return 基础信息实体，不存在返回null
     */
    @Override
    public BidBasicInfo selectByProjectId(Long projectId) {
        String sql = "SELECT id, project_id, project_name, purchaser, agent, signup_time, open_time, budget, period, pay_method, project_scope, source_project_name, source_budget, source_pay_method, created_at FROM bid_basic_info WHERE project_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, projectId);
        } catch (Exception e) {
            return null;
        }
    }
}
