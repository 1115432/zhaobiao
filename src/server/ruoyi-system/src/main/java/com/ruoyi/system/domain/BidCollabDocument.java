package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 协同文档表 bid_collab_document
 * 存储协同文档元数据，doc_name对应Yjs room名
 * 与文档快照表、协同批注表、协同任务表通过doc_name关联
 *
 * @author system
 */
public class BidCollabDocument
{
    /** 主键ID */
    private Long id;

    /** 文档唯一标识（对应Yjs room名） */
    private String docName;

    /** 文档显示标题 */
    private String docTitle;

    /** 文档类型：docx/xlsx/pdf */
    private String docType;

    /** 关联项目ID */
    private Long projectId;

    /** 当前版本号 */
    private Integer currentVersion;

    /** 创建人 */
    private String createdBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 最后修改人 */
    private String updatedBy;

    /** 最后修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 删除标志（0=存在 2=删除） */
    private String delFlag;

    /** 项目名称（关联查询，非表字段） */
    private String projectName;

    /** 文档内容文本（非表字段，用于保存时传递） */
    private String contentText;

    // ============================================================
    // Getter / Setter
    // ============================================================

    /** 获取主键ID */
    public Long getId()
    {
        return id;
    }

    /** 设置主键ID */
    public void setId(Long id)
    {
        this.id = id;
    }

    /** 获取文档唯一标识 */
    public String getDocName()
    {
        return docName;
    }

    /** 设置文档唯一标识 */
    public void setDocName(String docName)
    {
        this.docName = docName;
    }

    /** 获取文档显示标题 */
    public String getDocTitle()
    {
        return docTitle;
    }

    /** 设置文档显示标题 */
    public void setDocTitle(String docTitle)
    {
        this.docTitle = docTitle;
    }

    /** 获取文档类型 */
    public String getDocType()
    {
        return docType;
    }

    /** 设置文档类型 */
    public void setDocType(String docType)
    {
        this.docType = docType;
    }

    /** 获取关联项目ID */
    public Long getProjectId()
    {
        return projectId;
    }

    /** 设置关联项目ID */
    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    /** 获取当前版本号 */
    public Integer getCurrentVersion()
    {
        return currentVersion;
    }

    /** 设置当前版本号 */
    public void setCurrentVersion(Integer currentVersion)
    {
        this.currentVersion = currentVersion;
    }

    /** 获取创建人 */
    public String getCreatedBy()
    {
        return createdBy;
    }

    /** 设置创建人 */
    public void setCreatedBy(String createdBy)
    {
        this.createdBy = createdBy;
    }

    /** 获取创建时间 */
    public Date getCreateTime()
    {
        return createTime;
    }

    /** 设置创建时间 */
    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    /** 获取最后修改人 */
    public String getUpdatedBy()
    {
        return updatedBy;
    }

    /** 设置最后修改人 */
    public void setUpdatedBy(String updatedBy)
    {
        this.updatedBy = updatedBy;
    }

    /** 获取最后修改时间 */
    public Date getUpdateTime()
    {
        return updateTime;
    }

    /** 设置最后修改时间 */
    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    /** 获取删除标志 */
    public String getDelFlag()
    {
        return delFlag;
    }

    /** 设置删除标志 */
    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    /** 获取项目名称（关联查询） */
    public String getProjectName()
    {
        return projectName;
    }

    /** 设置项目名称（关联查询） */
    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    /** 获取文档内容文本 */
    public String getContentText()
    {
        return contentText;
    }

    /** 设置文档内容文本 */
    public void setContentText(String contentText)
    {
        this.contentText = contentText;
    }

    @Override
    public String toString()
    {
        return "BidCollabDocument{id=" + id
                + ", docName='" + docName + '\''
                + ", docTitle='" + docTitle + '\''
                + ", currentVersion=" + currentVersion
                + ", projectId=" + projectId + '}';
    }
}
