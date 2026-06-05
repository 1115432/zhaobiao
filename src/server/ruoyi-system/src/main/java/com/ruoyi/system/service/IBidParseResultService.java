package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidParseResult;

/**
 * 标书解析结果 服务层
 * 提供解析结果的增删改查及状态变更
 *
 * @author system
 */
public interface IBidParseResultService
{
    /**
     * 按主键查询解析结果
     *
     * @param id 主键ID
     * @return 解析结果
     */
    BidParseResult selectBidParseResultById(Long id);

    /**
     * 按项目ID查询解析结果列表
     *
     * @param projectId 项目ID
     * @return 解析结果列表
     */
    List<BidParseResult> selectBidParseResultByProjectId(Long projectId);

    /**
     * 按状态查询解析结果列表
     *
     * @param parseStatus 解析状态，传null时返回全部
     * @return 解析结果列表
     */
    List<BidParseResult> selectBidParseResultList(String parseStatus);

    /**
     * 新增解析结果
     *
     * @param record 解析结果实体
     * @return 影响行数
     */
    int insertBidParseResult(BidParseResult record);

    /**
     * 更新解析结果
     *
     * @param record 解析结果实体（id必填）
     * @return 影响行数
     */
    int updateBidParseResult(BidParseResult record);

    /**
     * 更新解析状态
     *
     * @param id          主键ID
     * @param parseStatus 新状态
     * @return 影响行数
     */
    int updateParseStatus(Long id, String parseStatus);

    /**
     * 逻辑删除解析结果
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidParseResultById(Long id);
}
