package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidRiskAlert;
import com.ruoyi.system.mapper.BidRiskAlertMapper;
import com.ruoyi.system.service.IBidRiskAlertService;

/**
 * 风险预警 服务实现
 * 代理Mapper层CRUD，提供处理状态变更
 *
 * @author system
 */
@Service
public class BidRiskAlertServiceImpl implements IBidRiskAlertService
{
    @Autowired
    private BidRiskAlertMapper bidRiskAlertMapper;

    @Override
    public BidRiskAlert selectBidRiskAlertById(Long id)
    {
        return bidRiskAlertMapper.selectBidRiskAlertById(id);
    }

    @Override
    public List<BidRiskAlert> selectBidRiskAlertByProjectId(Long projectId)
    {
        return bidRiskAlertMapper.selectBidRiskAlertByProjectId(projectId);
    }

    @Override
    public List<BidRiskAlert> selectBidRiskAlertByParseResultId(Long parseResultId)
    {
        return bidRiskAlertMapper.selectBidRiskAlertByParseResultId(parseResultId);
    }

    @Override
    public List<BidRiskAlert> selectBidRiskAlertList(String riskType, String riskLevel, String status)
    {
        return bidRiskAlertMapper.selectBidRiskAlertList(riskType, riskLevel, status);
    }

    @Override
    public int insertBidRiskAlert(BidRiskAlert record)
    {
        return bidRiskAlertMapper.insertBidRiskAlert(record);
    }

    @Override
    public int updateBidRiskAlert(BidRiskAlert record)
    {
        return bidRiskAlertMapper.updateBidRiskAlert(record);
    }

    @Override
    public int updateRiskStatus(Long id, String status, Long handlerId)
    {
        return bidRiskAlertMapper.updateRiskStatus(id, status, handlerId);
    }

    @Override
    public int deleteBidRiskAlertById(Long id)
    {
        return bidRiskAlertMapper.deleteBidRiskAlertById(id);
    }

    @Override
    public int deleteByParseResultId(Long parseResultId)
    {
        return bidRiskAlertMapper.deleteByParseResultId(parseResultId);
    }
}
