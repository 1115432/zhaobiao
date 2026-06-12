package com.ai.parse.dao;

import com.ai.parse.entity.BidBizRequirement;
import java.util.List;

/**
 * 商务资质要求DAO接口
 * 提供商务资质要求的批量插入和按项目查询操作
 * 追加提问时通过batchInsert新增行（不更新已有行）
 */
public interface BidBizRequirementDao {

    /**
     * 批量插入商务要求
     * 首次提取或追加提问时调用，新增行而非更新
     * @param requirements 商务要求实体列表
     * @return 影响行数
     */
    int batchInsert(List<BidBizRequirement> requirements);

    /**
     * 按项目ID查询商务要求列表
     * 用于项目详情展示，按要求编号排序
     * @param projectId 项目ID
     * @return 商务要求列表
     */
    List<BidBizRequirement> selectByProjectId(Long projectId);
}
