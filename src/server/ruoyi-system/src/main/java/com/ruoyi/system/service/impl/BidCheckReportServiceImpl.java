package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidCheckReport;
import com.ruoyi.system.mapper.BidCheckReportMapper;
import com.ruoyi.system.service.IBidCheckReportService;

/**
 * 合规检查报告 服务实现
 * 代理Mapper层CRUD，提供检查状态变更
 *
 * @author system
 */
@Service
public class BidCheckReportServiceImpl implements IBidCheckReportService
{
    @Autowired
    private BidCheckReportMapper bidCheckReportMapper;

    @Override
    public BidCheckReport selectBidCheckReportById(Long id)
    {
        return bidCheckReportMapper.selectBidCheckReportById(id);
    }

    @Override
    public List<BidCheckReport> selectBidCheckReportByProjectId(Long projectId)
    {
        return bidCheckReportMapper.selectBidCheckReportByProjectId(projectId);
    }

    @Override
    public List<BidCheckReport> selectBidCheckReportList(String checkStatus)
    {
        return bidCheckReportMapper.selectBidCheckReportList(checkStatus);
    }

    @Override
    public int insertBidCheckReport(BidCheckReport record)
    {
        return bidCheckReportMapper.insertBidCheckReport(record);
    }

    @Override
    public int updateBidCheckReport(BidCheckReport record)
    {
        return bidCheckReportMapper.updateBidCheckReport(record);
    }

    @Override
    public int updateCheckStatus(Long id, String checkStatus)
    {
        return bidCheckReportMapper.updateCheckStatus(id, checkStatus);
    }

    @Override
    public int deleteBidCheckReportById(Long id)
    {
        return bidCheckReportMapper.deleteBidCheckReportById(id);
    }
}
