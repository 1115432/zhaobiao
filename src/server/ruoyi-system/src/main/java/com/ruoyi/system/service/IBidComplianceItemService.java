package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidComplianceItem;

/**
 * 合规审查项 服务层
 * 提供合规审查项的增删改查及批量操作
 *
 * @author system
 */
public interface IBidComplianceItemService
{
    BidComplianceItem selectBidComplianceItemById(Long id);
    List<BidComplianceItem> selectBidComplianceItemByProjectId(Long projectId);
    List<BidComplianceItem> selectBidComplianceItemList(Long projectId, String category, String status);
    int insertBidComplianceItem(BidComplianceItem record);
    int batchInsertBidComplianceItem(List<BidComplianceItem> list);
    int updateBidComplianceItem(BidComplianceItem record);
    int deleteBidComplianceItemById(Long id);
    int deleteBidComplianceItemByProjectId(Long projectId);

    /**
     * 按解析结果ID逻辑删除合规审查项
     */
    int deleteByParseResultId(Long parseResultId);

    /**
     * 按检查报告ID查询合规项列表
     */
    List<BidComplianceItem> selectByCheckReportId(Long checkReportId);

    /**
     * 统计指定检查报告下未修复的高危问题数
     */
    int countUnfixedHighIssues(Long checkReportId);
}
