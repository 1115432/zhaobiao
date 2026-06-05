package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 项目里程碑表 bid_project_milestone
 * 承载项目关键节点，支持新增/标记完成/逾期自动标注
 * 系统当前无里程碑概念，此表为全新增加
 *
 * @author system
 */
public class BidProjectMilestone
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 项目ID，关联 bid_project.project_id */
    private Long projectId;

    /** 里程碑名称，最长100字符 */
    private String name;

    /** 计划日期，里程碑预期完成日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date planDate;

    /**
     * 状态
     * 已完成 / 待完成 / 已逾期
     * DeadlineWarningJob 定时扫描将过期节点自动标记为"已逾期"
     */
    private String status;

    /** 实际完成时间，标记完成时写入 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    /** 创建时间，默认当前时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // 扩展字段（非数据库列，用于关联查询展示）
    // ============================================================

    /** 项目名称（关联 bid_project 查询） */
    private String projectName;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public Date getPlanDate()
    {
        return planDate;
    }

    public void setPlanDate(Date planDate)
    {
        this.planDate = planDate;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getCompleteTime()
    {
        return completeTime;
    }

    public void setCompleteTime(Date completeTime)
    {
        this.completeTime = completeTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    @Override
    public String toString()
    {
        return "BidProjectMilestone{id=" + id
                + ", projectId=" + projectId
                + ", name='" + name + '\''
                + ", planDate=" + planDate
                + ", status='" + status + '\''
                + ", completeTime=" + completeTime + '}';
    }
}
