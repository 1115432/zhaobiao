package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidParseResult;
import com.ruoyi.system.mapper.BidParseResultMapper;
import com.ruoyi.system.service.IBidParseResultService;

/**
 * 标书解析结果 服务实现
 * 代理Mapper层CRUD，提供解析状态变更等业务逻辑
 *
 * @author system
 */
@Service
public class BidParseResultServiceImpl implements IBidParseResultService
{
    @Autowired
    private BidParseResultMapper bidParseResultMapper;

    @Override
    public BidParseResult selectBidParseResultById(Long id)
    {
        return bidParseResultMapper.selectBidParseResultById(id);
    }

    @Override
    public List<BidParseResult> selectBidParseResultByProjectId(Long projectId)
    {
        return bidParseResultMapper.selectBidParseResultByProjectId(projectId);
    }

    @Override
    public List<BidParseResult> selectBidParseResultList(String parseStatus)
    {
        return bidParseResultMapper.selectBidParseResultList(parseStatus);
    }

    @Override
    public int insertBidParseResult(BidParseResult record)
    {
        return bidParseResultMapper.insertBidParseResult(record);
    }

    @Override
    public int updateBidParseResult(BidParseResult record)
    {
        return bidParseResultMapper.updateBidParseResult(record);
    }

    @Override
    public int updateParseStatus(Long id, String parseStatus)
    {
        return bidParseResultMapper.updateParseStatus(id, parseStatus);
    }

    @Override
    public int deleteBidParseResultById(Long id)
    {
        return bidParseResultMapper.deleteBidParseResultById(id);
    }
}
