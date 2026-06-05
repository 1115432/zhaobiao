package com.ruoyi.system.domain.vo;

import java.util.List;
import java.util.Map;

/**
 * 部门维度分析返回值
 * 包含按部门分组的已中标/未中标数量、各部门中标率
 * 用于 GET /stat/analysis/dept 接口返回
 *
 * @author system
 */
public class DeptAnalysisVO
{
    /** 各部门已中标/未中标数量，List<Map>，含 deptName(部门名)、wonCount、lostCount */
    private List<Map<String, Object>> deptCountData;

    /** 各部门中标率，List<Map>，含 deptName(部门名)、winRate */
    private List<Map<String, Object>> deptWinRateData;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public List<Map<String, Object>> getDeptCountData()
    {
        return deptCountData;
    }

    public void setDeptCountData(List<Map<String, Object>> deptCountData)
    {
        this.deptCountData = deptCountData;
    }

    public List<Map<String, Object>> getDeptWinRateData()
    {
        return deptWinRateData;
    }

    public void setDeptWinRateData(List<Map<String, Object>> deptWinRateData)
    {
        this.deptWinRateData = deptWinRateData;
    }
}
