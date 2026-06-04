package com.ruoyi.system.domain.vo;

import java.util.List;
import java.util.Map;

/**
 * 时间维度分析返回值
 * 包含按时间段（月/季/年）分组的项目数量趋势、中标率趋势、金额趋势
 * 用于 GET /stat/analysis/time 接口返回
 *
 * @author system
 */
public class TimeAnalysisVO
{
    /** 各时间段投标数/已中标/未中标数量，List<Map>，含 period(时间段)、bidCount、wonCount、lostCount */
    private List<Map<String, Object>> countTrend;

    /** 各时间段中标率，List<Map>，含 period(时间段)、winRate */
    private List<Map<String, Object>> winRateTrend;

    /** 各时间段投标总额/中标金额，List<Map>，含 period(时间段)、budgetTotal、bidAmountTotal */
    private List<Map<String, Object>> amountTrend;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public List<Map<String, Object>> getCountTrend()
    {
        return countTrend;
    }

    public void setCountTrend(List<Map<String, Object>> countTrend)
    {
        this.countTrend = countTrend;
    }

    public List<Map<String, Object>> getWinRateTrend()
    {
        return winRateTrend;
    }

    public void setWinRateTrend(List<Map<String, Object>> winRateTrend)
    {
        this.winRateTrend = winRateTrend;
    }

    public List<Map<String, Object>> getAmountTrend()
    {
        return amountTrend;
    }

    public void setAmountTrend(List<Map<String, Object>> amountTrend)
    {
        this.amountTrend = amountTrend;
    }
}
