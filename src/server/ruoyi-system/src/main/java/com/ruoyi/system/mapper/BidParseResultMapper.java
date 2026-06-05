package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidParseResult;
import org.apache.ibatis.annotations.Param;

/**
 * 标书解析结果 数据层
 * 对应表：bid_parse_result
 * 提供解析结果的CRUD及按项目/状态查询
 *
 * @author system
 */
public interface BidParseResultMapper
{
    /**
     * 按主键查询解析结果
     *
     * @param id 主键ID
     * @return 解析结果
     */
    BidParseResult selectBidParseResultById(@Param("id") Long id);

    /**
     * 按项目ID查询解析结果列表
     * 一个项目可能有多次解析记录
     *
     * @param projectId 项目ID
     * @return 解析结果列表
     */
    List<BidParseResult> selectBidParseResultByProjectId(@Param("projectId") Long projectId);

    /**
     * 按解析状态查询解析结果列表
     * 用于分页展示
     *
     * @param parseStatus 解析状态，传null时返回全部
     * @return 解析结果列表
     */
    List<BidParseResult> selectBidParseResultList(@Param("parseStatus") String parseStatus);

    /**
     * 新增解析结果
     *
     * @param record 解析结果实体
     * @return 影响行数
     */
    int insertBidParseResult(BidParseResult record);

    /**
     * 更新解析结果
     * 仅更新非空字段
     *
     * @param record 解析结果实体（id必填）
     * @return 影响行数
     */
    int updateBidParseResult(BidParseResult record);

    /**
     * 更新解析状态
     * 仅更新parse_status字段
     *
     * @param id          主键ID
     * @param parseStatus 新状态
     * @return 影响行数
     */
    int updateParseStatus(@Param("id") Long id, @Param("parseStatus") String parseStatus);

    /**
     * 逻辑删除解析结果
     * 将is_valid设为0
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidParseResultById(@Param("id") Long id);
}
