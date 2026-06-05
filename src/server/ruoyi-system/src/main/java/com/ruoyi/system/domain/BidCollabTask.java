package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 协同任务表 bid_collab_task
 * 存储协同编辑中的任务分配数据
 * 创建任务时同步写入bid_todo_task待办，并推送协同消息
 *
 * @author system
 */
public class BidCollabTask
{
    /** 主键ID */
    private Long id;

    /** 文档唯一标识 */
    private String docName;

    /** 任务标题 */
    private String title;

    /** 指派人用户ID */
    private Long assigneeId;

    /** 指派人姓名 */
    private String assigneeName;

    /** 创建人用户ID */
    private Long creatorId;

    /** 任务说明 */
    private String description;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deadline;

    /** 状态：0待处理 1已完成 2已逾期 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 删除标志（0=存在 2=删除） */
    private String delFlag;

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

    /** 获取任务标题 */
    public String getTitle()
    {
        return title;
    }

    /** 设置任务标题 */
    public void setTitle(String title)
    {
        this.title = title;
    }

    /** 获取指派人用户ID */
    public Long getAssigneeId()
    {
        return assigneeId;
    }

    /** 设置指派人用户ID */
    public void setAssigneeId(Long assigneeId)
    {
        this.assigneeId = assigneeId;
    }

    /** 获取指派人姓名 */
    public String getAssigneeName()
    {
        return assigneeName;
    }

    /** 设置指派人姓名 */
    public void setAssigneeName(String assigneeName)
    {
        this.assigneeName = assigneeName;
    }

    /** 获取创建人用户ID */
    public Long getCreatorId()
    {
        return creatorId;
    }

    /** 设置创建人用户ID */
    public void setCreatorId(Long creatorId)
    {
        this.creatorId = creatorId;
    }

    /** 获取任务说明 */
    public String getDescription()
    {
        return description;
    }

    /** 设置任务说明 */
    public void setDescription(String description)
    {
        this.description = description;
    }

    /** 获取截止时间 */
    public Date getDeadline()
    {
        return deadline;
    }

    /** 设置截止时间 */
    public void setDeadline(Date deadline)
    {
        this.deadline = deadline;
    }

    /** 获取任务状态 */
    public Integer getStatus()
    {
        return status;
    }

    /** 设置任务状态 */
    public void setStatus(Integer status)
    {
        this.status = status;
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

    /** 获取更新时间 */
    public Date getUpdateTime()
    {
        return updateTime;
    }

    /** 设置更新时间 */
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

    @Override
    public String toString()
    {
        return "BidCollabTask{id=" + id
                + ", docName='" + docName + '\''
                + ", title='" + title + '\''
                + ", assigneeId=" + assigneeId
                + ", status=" + status + '}';
    }
}
