package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidComplianceItem;
import com.ruoyi.system.mapper.BidComplianceItemMapper;
import com.ruoyi.system.service.IBidComplianceItemService;

/**
 * 合规审查项 服务实现
 * 代理Mapper层CRUD，支持批量插入和按项目清除
 *
 * @author system
 */
@Service
public class BidComplianceItemServiceImpl implements IBidComplianceItemService
{
    @Autowired
    private BidComplianceItemMapper bidComplianceItemMapper;

    @Override
    public BidComplianceItem selectBidComplianceItemById(Long id)
    {
        return bidComplianceItemMapper.selectBidComplianceItemById(id);
    }

    @Override
    public List<BidComplianceItem> selectBidComplianceItemByProjectId(Long projectId)
    {
        return bidComplianceItemMapper.selectBidComplianceItemByProjectId(projectId);
    }

    @Override
    public List<BidComplianceItem> selectBidComplianceItemList(Long projectId, String category, String status)
    {
        return bidComplianceItemMapper.selectBidComplianceItemList(projectId, category, status);
    }

    @Override
    public int insertBidComplianceItem(BidComplianceItem record)
    {
        return bidComplianceItemMapper.insertBidComplianceItem(record);
    }

    @Override
    public int batchInsertBidComplianceItem(List<BidComplianceItem> list)
    {
        return bidComplianceItemMapper.batchInsertBidComplianceItem(list);
    }

    @Override
    public int updateBidComplianceItem(BidComplianceItem record)
    {
        return bidComplianceItemMapper.updateBidComplianceItem(record);
    }

    @Override
    public int deleteBidComplianceItemById(Long id)
    {
        return bidComplianceItemMapper.deleteBidComplianceItemById(id);
    }

    @Override
    public int deleteBidComplianceItemByProjectId(Long projectId)
    {
        return bidComplianceItemMapper.deleteBidComplianceItemByProjectId(projectId);
    }

    @Override
    public int deleteByParseResultId(Long parseResultId)
    {
        return bidComplianceItemMapper.deleteByParseResultId(parseResultId);
    }

    @Override
    public List<BidComplianceItem> selectByCheckReportId(Long checkReportId)
    {
        return bidComplianceItemMapper.selectByCheckReportId(checkReportId);
    }

    @Override
    public int countUnfixedHighIssues(Long checkReportId)
    {
        return bidComplianceItemMapper.countUnfixedHighIssues(checkReportId);
    }
}
