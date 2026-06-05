package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidGenerateTask;

/**
 * 文件生成任务 服务层
 * 提供生成任务的增删改查及状态/审核变更
 *
 * @author system
 */
public interface IBidGenerateTaskService
{
    BidGenerateTask selectBidGenerateTaskById(Long id);
    List<BidGenerateTask> selectBidGenerateTaskByProjectId(Long projectId);
    List<BidGenerateTask> selectBidGenerateTaskList(String generateStatus, String reviewStatus);
    int insertBidGenerateTask(BidGenerateTask record);
    int updateBidGenerateTask(BidGenerateTask record);
    int updateGenerateStatus(Long id, String generateStatus);
    int updateReviewStatus(Long id, String reviewStatus, Long reviewerId, String reviewComment);
    int deleteBidGenerateTaskById(Long id);
}
