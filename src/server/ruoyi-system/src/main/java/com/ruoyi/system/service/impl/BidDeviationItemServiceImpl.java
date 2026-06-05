package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidDeviationItem;
import com.ruoyi.system.mapper.BidDeviationItemMapper;
import com.ruoyi.system.service.IBidDeviationItemService;

/**
 * 偏离表项 服务实现
 * 代理Mapper层CRUD，支持批量插入和按项目清除
 *
 * @author system
 */
@Service
public class BidDeviationItemServiceImpl implements IBidDeviationItemService
{
    @Autowired
    private BidDeviationItemMapper bidDeviationItemMapper;

    @Override
    public BidDeviationItem selectBidDeviationItemById(Long id)
    {
        return bidDeviationItemMapper.selectBidDeviationItemById(id);
    }

    @Override
    public List<BidDeviationItem> selectBidDeviationItemByProjectId(Long projectId)
    {
        return bidDeviationItemMapper.selectBidDeviationItemByProjectId(projectId);
    }

    @Override
    public List<BidDeviationItem> selectBidDeviationItemList(Long projectId, String deviationType)
    {
        return bidDeviationItemMapper.selectBidDeviationItemList(projectId, deviationType);
    }

    @Override
    public int insertBidDeviationItem(BidDeviationItem record)
    {
        return bidDeviationItemMapper.insertBidDeviationItem(record);
    }

    @Override
    public int batchInsertBidDeviationItem(List<BidDeviationItem> list)
    {
        return bidDeviationItemMapper.batchInsertBidDeviationItem(list);
    }

    @Override
    public int updateBidDeviationItem(BidDeviationItem record)
    {
        return bidDeviationItemMapper.updateBidDeviationItem(record);
    }

    @Override
    public int deleteBidDeviationItemById(Long id)
    {
        return bidDeviationItemMapper.deleteBidDeviationItemById(id);
    }

    @Override
    public int deleteBidDeviationItemByProjectId(Long projectId)
    {
        return bidDeviationItemMapper.deleteBidDeviationItemByProjectId(projectId);
    }
}
