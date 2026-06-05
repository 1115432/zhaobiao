package com.ruoyi.system.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 数据导出请求体
 * 用于 POST /stat/export 接口入参
 * 含导出格式、时间范围、部门范围等筛选条件
 *
 * @author system
 */
public class ExportRequest
{
    /** 导出格式（Excel/PDF） */
    private String format;

    /** 导出时间范围-起始 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date timeRangeStart;

    /** 导出时间范围-结束 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date timeRangeEnd;

    /** 部门范围，逗号分隔部门ID，空表示全公司 */
    private String deptScope;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public String getFormat()
    {
        return format;
    }

    public void setFormat(String format)
    {
        this.format = format;
    }

    public Date getTimeRangeStart()
    {
        return timeRangeStart;
    }

    public void setTimeRangeStart(Date timeRangeStart)
    {
        this.timeRangeStart = timeRangeStart;
    }

    public Date getTimeRangeEnd()
    {
        return timeRangeEnd;
    }

    public void setTimeRangeEnd(Date timeRangeEnd)
    {
        this.timeRangeEnd = timeRangeEnd;
    }

    public String getDeptScope()
    {
        return deptScope;
    }

    public void setDeptScope(String deptScope)
    {
        this.deptScope = deptScope;
    }
}
