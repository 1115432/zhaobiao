package com.ruoyi.system.domain;

import java.util.Date;
import java.util.List;

/**
 * 竞争对手档案实体
 * 对应表：bid_competitor，用于沉淀竞争对手基础信息
 */
public class BidCompetitor
{
    /** 主键，雪花ID */
    private Long id;

    /** 企业名称 */
    private String companyName;

    /** 所属行业（逗号分隔） */
    private String industry;

    /** 竞争关系类型：DIRECT/INDIRECT/POTENTIAL */
    private String competitionType;

    /** 企业性质 */
    private String companyNature;

    /** 注册资本描述 */
    private String registeredCapital;

    /** 优势描述 */
    private String advantage;

    /** 劣势描述 */
    private String weakness;

    /** 创建人ID */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 更新人ID */
    private Long updateBy;

    /** 更新时间 */
    private Date updateTime;

    /** 历史参标次数（统计字段） */
    private Integer totalBidTimes;

    /** 历史中标次数（统计字段） */
    private Integer totalWinTimes;

    /** 最近投标记录列表（视图字段） */
    private List<BidCompetitorBidRecord> recentBidRecords;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public String getIndustry()
    {
        return industry;
    }

    public void setIndustry(String industry)
    {
        this.industry = industry;
    }

    public String getCompetitionType()
    {
        return competitionType;
    }

    public void setCompetitionType(String competitionType)
    {
        this.competitionType = competitionType;
    }

    public String getCompanyNature()
    {
        return companyNature;
    }

    public void setCompanyNature(String companyNature)
    {
        this.companyNature = companyNature;
    }

    public String getRegisteredCapital()
    {
        return registeredCapital;
    }

    public void setRegisteredCapital(String registeredCapital)
    {
        this.registeredCapital = registeredCapital;
    }

    public String getAdvantage()
    {
        return advantage;
    }

    public void setAdvantage(String advantage)
    {
        this.advantage = advantage;
    }

    public String getWeakness()
    {
        return weakness;
    }

    public void setWeakness(String weakness)
    {
        this.weakness = weakness;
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

    public Long getUpdateBy()
    {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy)
    {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public Integer getTotalBidTimes()
    {
        return totalBidTimes;
    }

    public void setTotalBidTimes(Integer totalBidTimes)
    {
        this.totalBidTimes = totalBidTimes;
    }

    public Integer getTotalWinTimes()
    {
        return totalWinTimes;
    }

    public void setTotalWinTimes(Integer totalWinTimes)
    {
        this.totalWinTimes = totalWinTimes;
    }

    public List<BidCompetitorBidRecord> getRecentBidRecords()
    {
        return recentBidRecords;
    }

    public void setRecentBidRecords(List<BidCompetitorBidRecord> recentBidRecords)
    {
        this.recentBidRecords = recentBidRecords;
    }
}
