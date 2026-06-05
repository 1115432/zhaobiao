package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 竞争对手投标记录实体
 * 对应表：bid_competitor_bid_record，记录对手参与项目情况
 */
public class BidCompetitorBidRecord
{
    /** 主键，雪花ID */
    private Long id;

    /** 竞争对手ID */
    private Long competitorId;

    /** 投标项目名称 */
    private String projectName;

    /** 投标时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd")
    @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date bidTime;

    /** 投标报价（万元） */
    private java.math.BigDecimal bidAmount;

    /** 投标结果：WIN/LOSE/UNKNOWN */
    private String result;

    /** 评分情况 */
    private String score;

    /** 创建时间 */
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getCompetitorId()
    {
        return competitorId;
    }

    public void setCompetitorId(Long competitorId)
    {
        this.competitorId = competitorId;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public Date getBidTime()
    {
        return bidTime;
    }

    public void setBidTime(Date bidTime)
    {
        this.bidTime = bidTime;
    }

    public java.math.BigDecimal getBidAmount()
    {
        return bidAmount;
    }

    public void setBidAmount(java.math.BigDecimal bidAmount)
    {
        this.bidAmount = bidAmount;
    }

    public String getResult()
    {
        return result;
    }

    public void setResult(String result)
    {
        this.result = result;
    }

    public String getScore()
    {
        return score;
    }

    public void setScore(String score)
    {
        this.score = score;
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
