package com.ruoyi.system.domain.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 项目全景看板返回值
 * 包含状态分布、中标率、金额汇总等核心指标
 * 用于 GET /stat/panorama 接口返回
 *
 * @author system
 */
public class PanoramaVO
{
    /** 各状态项目数量，List<Map>，每条含 status(状态名) 和 count(数量) */
    private List<Map<String, Object>> statusDist;

    /** 整体中标率 = 已中标 / (已中标 + 未中标) × 100 */
    private BigDecimal winRate;

    /** 预算总额（万元） */
    private BigDecimal budgetTotal;

    /** 中标总额（万元） */
    private BigDecimal bidAmountTotal;

    /** 平均单项金额（万元） = 中标总额 / 已中标项目数 */
    private BigDecimal avgAmount;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public List<Map<String, Object>> getStatusDist()
    {
        return statusDist;
    }

    public void setStatusDist(List<Map<String, Object>> statusDist)
    {
        this.statusDist = statusDist;
    }

    public BigDecimal getWinRate()
    {
        return winRate;
    }

    public void setWinRate(BigDecimal winRate)
    {
        this.winRate = winRate;
    }

    public BigDecimal getBudgetTotal()
    {
        return budgetTotal;
    }

    public void setBudgetTotal(BigDecimal budgetTotal)
    {
        this.budgetTotal = budgetTotal;
    }

    public BigDecimal getBidAmountTotal()
    {
        return bidAmountTotal;
    }

    public void setBidAmountTotal(BigDecimal bidAmountTotal)
    {
        this.bidAmountTotal = bidAmountTotal;
    }

    public BigDecimal getAvgAmount()
    {
        return avgAmount;
    }

    public void setAvgAmount(BigDecimal avgAmount)
    {
        this.avgAmount = avgAmount;
    }
}
