package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidRiskAlert;

/**
 * 风险预警 服务层
 * 提供风险预警的增删改查及处理状态变更
 *
 * @author system
 */
public interface IBidRiskAlertService
{
    BidRiskAlert selectBidRiskAlertById(Long id);
    List<BidRiskAlert> selectBidRiskAlertByProjectId(Long projectId);
    List<BidRiskAlert> selectBidRiskAlertByParseResultId(Long parseResultId);
    List<BidRiskAlert> selectBidRiskAlertList(String riskType, String riskLevel, String status);
    int insertBidRiskAlert(BidRiskAlert record);
    int updateBidRiskAlert(BidRiskAlert record);
    int updateRiskStatus(Long id, String status, Long handlerId);
    int deleteBidRiskAlertById(Long id);

    /**
     * 按解析结果ID逻辑删除风险预警
     */
    int deleteByParseResultId(Long parseResultId);
}
