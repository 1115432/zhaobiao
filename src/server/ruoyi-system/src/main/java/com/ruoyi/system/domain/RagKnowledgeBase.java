package com.ruoyi.system.domain;

import java.util.Date;

/**
 * RAG知识库主表实体，对应 rag_knowledge_base
 */
public class RagKnowledgeBase
{
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String iconColor;
    private String attr;
    private Integer fileCount;
    private Long totalSize;
    private Integer vectorCount;
    private Integer mountCount;
    private String collectionName;
    private Integer embeddingDimension;
    private String indexType;
    private String metricType;
    private Long projectId;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
    private String delFlag;

    /** 非持久化：当前被项目挂载次数 */
    private Integer mountedCount;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getIcon()
    {
        return icon;
    }

    public void setIcon(String icon)
    {
        this.icon = icon;
    }

    public String getIconColor()
    {
        return iconColor;
    }

    public void setIconColor(String iconColor)
    {
        this.iconColor = iconColor;
    }

    public String getAttr()
    {
        return attr;
    }

    public void setAttr(String attr)
    {
        this.attr = attr;
    }

    public Integer getFileCount()
    {
        return fileCount;
    }

    public void setFileCount(Integer fileCount)
    {
        this.fileCount = fileCount;
    }

    public Long getTotalSize()
    {
        return totalSize;
    }

    public void setTotalSize(Long totalSize)
    {
        this.totalSize = totalSize;
    }

    public Integer getVectorCount()
    {
        return vectorCount;
    }

    public void setVectorCount(Integer vectorCount)
    {
        this.vectorCount = vectorCount;
    }

    public Integer getMountCount()
    {
        return mountCount;
    }

    public void setMountCount(Integer mountCount)
    {
        this.mountCount = mountCount;
    }

    public String getCollectionName()
    {
        return collectionName;
    }

    public void setCollectionName(String collectionName)
    {
        this.collectionName = collectionName;
    }

    public Integer getEmbeddingDimension()
    {
        return embeddingDimension;
    }

    public void setEmbeddingDimension(Integer embeddingDimension)
    {
        this.embeddingDimension = embeddingDimension;
    }

    public String getIndexType()
    {
        return indexType;
    }

    public void setIndexType(String indexType)
    {
        this.indexType = indexType;
    }

    public String getMetricType()
    {
        return metricType;
    }

    public void setMetricType(String metricType)
    {
        this.metricType = metricType;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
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

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public Integer getMountedCount()
    {
        return mountedCount;
    }

    public void setMountedCount(Integer mountedCount)
    {
        this.mountedCount = mountedCount;
    }
}
