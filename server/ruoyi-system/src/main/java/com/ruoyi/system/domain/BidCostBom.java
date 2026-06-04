package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 工程量清单主表实体
 * 对应表：bid_cost_bom，承载清单基础信息及条目JSON
 */
public class BidCostBom
{
    /** 主键，雪花ID */
    private Long id;

    /** 清单名称 */
    private String bomName;

    /** 关联项目ID */
    private Long projectId;

    /** 清单状态：DRAFT/REVIEW/ACTIVE/REJECTED */
    private String status;

    /** 清单总金额 */
    private BigDecimal totalAmount;

    /** 预算限值 */
    private BigDecimal budgetLimit;

    /** 是否超限标志 0/1 */
    private Integer overLimitFlag;

    /** 条目明细JSON */
    private String itemsJson;

    /** 创建人ID */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 更新人ID */
    private Long updateBy;

    /** 更新时间 */
    private Date updateTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getBomName()
    {
        return bomName;
    }

    public void setBomName(String bomName)
    {
        this.bomName = bomName;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getBudgetLimit()
    {
        return budgetLimit;
    }

    public void setBudgetLimit(BigDecimal budgetLimit)
    {
        this.budgetLimit = budgetLimit;
    }

    public Integer getOverLimitFlag()
    {
        return overLimitFlag;
    }

    public void setOverLimitFlag(Integer overLimitFlag)
    {
        this.overLimitFlag = overLimitFlag;
    }

    public String getItemsJson()
    {
        return itemsJson;
    }

    public void setItemsJson(String itemsJson)
    {
        this.itemsJson = itemsJson;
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
}
