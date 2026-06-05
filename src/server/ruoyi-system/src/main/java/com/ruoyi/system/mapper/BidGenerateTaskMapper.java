package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidGenerateTask;
import org.apache.ibatis.annotations.Param;

/**
 * 文件生成任务 数据层
 * 对应表：bid_generate_task
 * 提供生成任务的CRUD及按项目/状态查询
 *
 * @author system
 */
public interface BidGenerateTaskMapper
{
    /**
     * 按主键查询生成任务
     *
     * @param id 主键ID
     * @return 生成任务
     */
    BidGenerateTask selectBidGenerateTaskById(@Param("id") Long id);

    /**
     * 按项目ID查询生成任务列表
     *
     * @param projectId 项目ID
     * @return 生成任务列表
     */
    List<BidGenerateTask> selectBidGenerateTaskByProjectId(@Param("projectId") Long projectId);

    /**
     * 按条件查询生成任务列表
     * 支持按生成状态、审核状态筛选
     *
     * @param generateStatus 生成状态，传null时不过滤
     * @param reviewStatus    审核状态，传null时不过滤
     * @return 生成任务列表
     */
    List<BidGenerateTask> selectBidGenerateTaskList(
            @Param("generateStatus") String generateStatus,
            @Param("reviewStatus") String reviewStatus);

    /**
     * 新增生成任务
     *
     * @param record 生成任务实体
     * @return 影响行数
     */
    int insertBidGenerateTask(BidGenerateTask record);

    /**
     * 更新生成任务
     * 仅更新非空字段
     *
     * @param record 生成任务实体（id必填）
     * @return 影响行数
     */
    int updateBidGenerateTask(BidGenerateTask record);

    /**
     * 更新生成状态
     *
     * @param id             主键ID
     * @param generateStatus 新状态
     * @return 影响行数
     */
    int updateGenerateStatus(@Param("id") Long id, @Param("generateStatus") String generateStatus);

    /**
     * 更新审核状态
     *
     * @param id           主键ID
     * @param reviewStatus 新审核状态
     * @param reviewerId   审核人ID
     * @param reviewComment 审核意见
     * @return 影响行数
     */
    int updateReviewStatus(@Param("id") Long id,
                           @Param("reviewStatus") String reviewStatus,
                           @Param("reviewerId") Long reviewerId,
                           @Param("reviewComment") String reviewComment);

    /**
     * 逻辑删除生成任务
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteBidGenerateTaskById(@Param("id") Long id);
}
