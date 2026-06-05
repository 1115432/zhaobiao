package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 模板引用副本实体
 * 对应表：bid_template_copy，记录模板引用生成的独立副本
 */
public class BidTemplateCopy
{
    /** 主键，雪花ID */
    private Long id;

    /** 原模板ID */
    private Long templateId;

    /** 关联项目ID */
    private Long projectId;

    /** 副本名称 */
    private String copyName;

    /** 副本文件URL */
    private String fileUrl;

    /** 副本原始文件名 */
    private String fileName;

    /** 创建人 */
    private Long createBy;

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

    public Long getTemplateId()
    {
        return templateId;
    }

    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getCopyName()
    {
        return copyName;
    }

    public void setCopyName(String copyName)
    {
        this.copyName = copyName;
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
