package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 知识条目实体
 * 对应表：bid_knowledge_item，承载历史档案、案例、行业标准、素材等条目
 */
public class BidKnowledgeItem
{
    /** 主键，雪花ID */
    private Long id;

    /** 条目类型：ARCHIVE/CASE/RIVAL/STANDARD/MATERIAL */
    private String itemType;

    /** 条目标题或名称 */
    private String title;

    /** 所属行业 */
    private String industry;

    /** 关联项目ID（历史档案/案例使用） */
    private Long projectId;

    /** 条目状态：IN_REVIEW/APPROVED/REJECTED/DISABLED */
    private String status;

    /** 案例亮点说明 */
    private String highlight;

    /** 附件URL（标准/素材使用） */
    private String fileUrl;

    /** 附件原文件名 */
    private String fileName;

    /** 有效期截止日（证书素材使用） */
    private Date validUntil;

    /** 素材类型 */
    private String materialType;

    /** 标准编号（行业标准使用） */
    private String standardCode;

    /** 标准版本号 */
    private String standardVersion;

    /** 标准状态：ACTIVE/OBSOLETE/PENDING */
    private String standardStatus;

    /** 引用次数 */
    private Integer refCount;

    /** 来源项目ID（归档入库使用） */
    private Long sourceId;

    /** 创建人ID */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 最后更新人 */
    private Long updateBy;

    /** 最后更新时间 */
    private Date updateTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getItemType()
    {
        return itemType;
    }

    public void setItemType(String itemType)
    {
        this.itemType = itemType;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getIndustry()
    {
        return industry;
    }

    public void setIndustry(String industry)
    {
        this.industry = industry;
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

    public String getHighlight()
    {
        return highlight;
    }

    public void setHighlight(String highlight)
    {
        this.highlight = highlight;
    }

    public String getFileUrl()
    {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl)
    {
        this.fileUrl = fileUrl;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public Date getValidUntil()
    {
        return validUntil;
    }

    public void setValidUntil(Date validUntil)
    {
        this.validUntil = validUntil;
    }

    public String getMaterialType()
    {
        return materialType;
    }

    public void setMaterialType(String materialType)
    {
        this.materialType = materialType;
    }

    public String getStandardCode()
    {
        return standardCode;
    }

    public void setStandardCode(String standardCode)
    {
        this.standardCode = standardCode;
    }

    public String getStandardVersion()
    {
        return standardVersion;
    }

    public void setStandardVersion(String standardVersion)
    {
        this.standardVersion = standardVersion;
    }

    public String getStandardStatus()
    {
        return standardStatus;
    }

    public void setStandardStatus(String standardStatus)
    {
        this.standardStatus = standardStatus;
    }

    public Integer getRefCount()
    {
        return refCount;
    }

    public void setRefCount(Integer refCount)
    {
        this.refCount = refCount;
    }

    public Long getSourceId()
    {
        return sourceId;
    }

    public void setSourceId(Long sourceId)
    {
        this.sourceId = sourceId;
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
