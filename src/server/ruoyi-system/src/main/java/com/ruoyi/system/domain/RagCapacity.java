package com.ruoyi.system.domain;

import java.util.Date;

/**
 * RAG容量配置实体，对应 rag_capacity
 */
public class RagCapacity
{
    private Long id;
    private String ownerType;
    private Long ownerId;
    private Long totalCapacity;
    private Long usedCapacity;
    private Date updateTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getOwnerType()
    {
        return ownerType;
    }

    public void setOwnerType(String ownerType)
    {
        this.ownerType = ownerType;
    }

    public Long getOwnerId()
    {
        return ownerId;
    }

    public void setOwnerId(Long ownerId)
    {
        this.ownerId = ownerId;
    }

    public Long getTotalCapacity()
    {
        return totalCapacity;
    }

    public void setTotalCapacity(Long totalCapacity)
    {
        this.totalCapacity = totalCapacity;
    }

    public Long getUsedCapacity()
    {
        return usedCapacity;
    }

    public void setUsedCapacity(Long usedCapacity)
    {
        this.usedCapacity = usedCapacity;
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
