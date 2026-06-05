package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidCheckReport;

/**
 * 合规检查报告 服务层
 * 提供检查报告的增删改查及状态变更
 *
 * @author system
 */
public interface IBidCheckReportService
{
    BidCheckReport selectBidCheckReportById(Long id);
    List<BidCheckReport> selectBidCheckReportByProjectId(Long projectId);
    List<BidCheckReport> selectBidCheckReportList(String checkStatus);
    int insertBidCheckReport(BidCheckReport record);
    int updateBidCheckReport(BidCheckReport record);
    int updateCheckStatus(Long id, String checkStatus);
    int deleteBidCheckReportById(Long id);
}
