package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 历史成本库实体
 * 对应表：bid_cost_history，沉淀归档后的成本快照
 */
public class BidCostHistory
{
    /** 主键，雪花ID */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 项目名称 */
    private String projectName;

    /** 所属行业 */
    private String industry;

    /** 总成本 */
    private BigDecimal totalCost;

    /** 工程量清单快照JSON */
    private String bomSnapshot;

    /** 数据来源：ARCHIVE/MANUAL */
    private String sourceType;

    /** 入库时间 */
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public String getIndustry()
    {
        return industry;
    }

    public void setIndustry(String industry)
    {
        this.industry = industry;
    }

    public BigDecimal getTotalCost()
    {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost)
    {
        this.totalCost = totalCost;
    }

    public String getBomSnapshot()
    {
        return bomSnapshot;
    }

    public void setBomSnapshot(String bomSnapshot)
    {
        this.bomSnapshot = bomSnapshot;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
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
