package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 成本分析报告实体
 * 对应表：bid_cost_report，用于保存报告内容
 */
public class BidCostReport
{
    /** 主键，雪花ID */
    private Long id;

    /** 关联清单ID */
    private Long bomId;

    /** 关联项目ID */
    private Long projectId;

    /** 报告标题 */
    private String reportTitle;

    /** 报告内容JSON */
    private String reportContent;

    /** 生成人ID */
    private Long createBy;

    /** 生成时间 */
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getBomId()
    {
        return bomId;
    }

    public void setBomId(Long bomId)
    {
        this.bomId = bomId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getReportTitle()
    {
        return reportTitle;
    }

    public void setReportTitle(String reportTitle)
    {
        this.reportTitle = reportTitle;
    }

    public String getReportContent()
    {
        return reportContent;
    }

    public void setReportContent(String reportContent)
    {
        this.reportContent = reportContent;
    }

    public Long getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(Long createBy)
    {
        this.createBy = createBy;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }
}
