package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidDeviationItem;

/**
 * 偏离表项 服务层
 * 提供偏离项的增删改查及批量操作
 *
 * @author system
 */
public interface IBidDeviationItemService
{
    BidDeviationItem selectBidDeviationItemById(Long id);
    List<BidDeviationItem> selectBidDeviationItemByProjectId(Long projectId);
    List<BidDeviationItem> selectBidDeviationItemList(Long projectId, String deviationType);
    int insertBidDeviationItem(BidDeviationItem record);
    int batchInsertBidDeviationItem(List<BidDeviationItem> list);
    int updateBidDeviationItem(BidDeviationItem record);
    int deleteBidDeviationItemById(Long id);
    int deleteBidDeviationItemByProjectId(Long projectId);
}
