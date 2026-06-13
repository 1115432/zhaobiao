package com.ai.parse.dao;

import com.ai.parse.entity.BidEssentialClause;
import java.util.List;

/**
 * 实质性条款DAO接口
 * 提供实质性条款的批量插入和按项目查询操作
 * 追加提问时通过batchInsert新增行（不更新已有行）
 */
public interface BidEssentialClauseDao {

    /**
     * 批量插入条款
     * 首次提取或追加提问时调用，新增行而非更新
     * @param clauses 条款实体列表
     * @return 影响行数
     */
    int batchInsert(List<BidEssentialClause> clauses);

    /**
     * 按项目ID查询条款列表
     * 用于项目详情展示，按条款编号排序
     * @param projectId 项目ID
     * @return 条款列表
     */
    List<BidEssentialClause> selectByProjectId(Long projectId);
}
