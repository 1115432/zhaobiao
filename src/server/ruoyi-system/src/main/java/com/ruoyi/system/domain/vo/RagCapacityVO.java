package com.ruoyi.system.domain.vo;

/**
 * RAG容量信息
 */
public class RagCapacityVO
{
    private Long totalCapacity;
    private Long usedCapacity;
    private Integer usedPercent;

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

    public Integer getUsedPercent()
    {
        return usedPercent;
    }

    public void setUsedPercent(Integer usedPercent)
    {
        this.usedPercent = usedPercent;
    }
}
