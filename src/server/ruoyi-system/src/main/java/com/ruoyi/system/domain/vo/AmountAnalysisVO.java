package com.ruoyi.system.domain.vo;

import java.util.List;
import java.util.Map;

/**
 * 金额维度分析返回值
 * 包含按金额区间分组的项目数量分布、各区间中标率
 * 用于 GET /stat/analysis/amount 接口返回
 *
 * @author system
 */
public class AmountAnalysisVO
{
    /** 各金额区间项目数量分布，List<Map>，含 amountRange(区间名)、count(数量) */
    private List<Map<String, Object>> amountDistData;

    /** 各金额区间中标率，List<Map>，含 amountRange(区间名)、winRate */
    private List<Map<String, Object>> amountWinRateData;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public List<Map<String, Object>> getAmountDistData()
    {
        return amountDistData;
    }

    public void setAmountDistData(List<Map<String, Object>> amountDistData)
    {
        this.amountDistData = amountDistData;
    }

    public List<Map<String, Object>> getAmountWinRateData()
    {
        return amountWinRateData;
    }

    public void setAmountWinRateData(List<Map<String, Object>> amountWinRateData)
    {
        this.amountWinRateData = amountWinRateData;
    }
}
