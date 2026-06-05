package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 统计导出记录表 bid_stat_export_log
 * 记录每次数据导出操作的操作人、时间、范围，确保留痕可追溯
 * 与 BidProjectStatusLog 职责分离：StatusLog 记录状态变更，本表记录导出操作
 *
 * @author system
 */
public class BidStatExportLog
{
    /** 主键 */
    private Long id;

    /** 操作人ID，关联 sys_user.user_id */
    private Long operatorId;

    /** 导出格式（Excel/PDF） */
    private String exportFormat;

    /** 导出时间范围-起始 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date timeRangeStart;

    /** 导出时间范围-结束 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date timeRangeEnd;

    /** 导出部门范围，逗号分隔部门ID，空表示全公司 */
    private String deptScope;

    /** 生成文件名 */
    private String fileName;

    /** 导出时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // 扩展字段（非数据库列，用于关联查询展示）
    // ============================================================

    /** 操作人名称（关联 sys_user 查询） */
    private String operatorName;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getOperatorId()
    {
        return operatorId;
    }

    public void setOperatorId(Long operatorId)
    {
        this.operatorId = operatorId;
    }

    public String getExportFormat()
    {
        return exportFormat;
    }

    public void setExportFormat(String exportFormat)
    {
        this.exportFormat = exportFormat;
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

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public String getOperatorName()
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    @Override
    public String toString()
    {
        return "BidStatExportLog{id=" + id
                + ", operatorId=" + operatorId
                + ", exportFormat='" + exportFormat + '\''
                + ", fileName='" + fileName + '\''
                + ", createTime=" + createTime + '}';
    }
}
