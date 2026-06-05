package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidGenerateTask;
import com.ruoyi.system.mapper.BidGenerateTaskMapper;
import com.ruoyi.system.service.IBidGenerateTaskService;

/**
 * 文件生成任务 服务实现
 * 代理Mapper层CRUD，提供生成状态和审核状态变更
 *
 * @author system
 */
@Service
public class BidGenerateTaskServiceImpl implements IBidGenerateTaskService
{
    @Autowired
    private BidGenerateTaskMapper bidGenerateTaskMapper;

    @Override
    public BidGenerateTask selectBidGenerateTaskById(Long id)
    {
        return bidGenerateTaskMapper.selectBidGenerateTaskById(id);
    }

    @Override
    public List<BidGenerateTask> selectBidGenerateTaskByProjectId(Long projectId)
    {
        return bidGenerateTaskMapper.selectBidGenerateTaskByProjectId(projectId);
    }

    @Override
    public List<BidGenerateTask> selectBidGenerateTaskList(String generateStatus, String reviewStatus)
    {
        return bidGenerateTaskMapper.selectBidGenerateTaskList(generateStatus, reviewStatus);
    }

    @Override
    public int insertBidGenerateTask(BidGenerateTask record)
    {
        return bidGenerateTaskMapper.insertBidGenerateTask(record);
    }

    @Override
    public int updateBidGenerateTask(BidGenerateTask record)
    {
        return bidGenerateTaskMapper.updateBidGenerateTask(record);
    }

    @Override
    public int updateGenerateStatus(Long id, String generateStatus)
    {
        return bidGenerateTaskMapper.updateGenerateStatus(id, generateStatus);
    }

    @Override
    public int updateReviewStatus(Long id, String reviewStatus, Long reviewerId, String reviewComment)
    {
        return bidGenerateTaskMapper.updateReviewStatus(id, reviewStatus, reviewerId, reviewComment);
    }

    @Override
    public int deleteBidGenerateTaskById(Long id)
    {
        return bidGenerateTaskMapper.deleteBidGenerateTaskById(id);
    }
}
