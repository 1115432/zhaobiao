package com.ai.parse.dao;

import com.ai.parse.entity.BidScoreRule;
import java.util.List;

/**
 * 商务评分细则DAO接口
 * 提供评分细则的批量插入和按项目查询操作
 * 追加提问时通过batchInsert新增行（不更新已有行）
 */
public interface BidScoreRuleDao {

    /**
     * 批量插入评分项
     * 首次提取或追加提问时调用，新增行而非更新
     * @param scoreRules 评分细则实体列表
     * @return 影响行数
     */
    int batchInsert(List<BidScoreRule> scoreRules);

    /**
     * 按项目ID查询评分列表
     * 用于项目详情展示，按评分项编号排序
     * @param projectId 项目ID
     * @return 评分细则列表
     */
    List<BidScoreRule> selectByProjectId(Long projectId);
}
