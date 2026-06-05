package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 招投标项目表 bid_project
 * 工作台聚合查询来源，承载项目基本信息、状态、成员、截止日期等
 *
 * @author system
 */
public class BidProject
{
    private static final long serialVersionUID = 1L;

    /** 项目主键 */
    private Long projectId;

    /** 项目名称 */
    private String projectName;

    /** 项目编号，唯一标识 */
    private String projectCode;

    /** 招标单位/业主单位 */
    private String ownerOrg;

    /**
     * 项目状态
     * 进行中 / 投标准备 / 审批中 / 已中标 / 方案制定 / 已结束
     */
    private String status;

    /** 完成进度，0-100 整数百分比 */
    private Integer progress;

    /** 投标截止日期，预警扫描的核心字段 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deadline;

    /** 预算金额（万元） */
    private java.math.BigDecimal budget;

    /** 项目类型（信息化建设 / 软件开发 / 系统集成 / 咨询服务 / 运维服务） */
    private String projectType;

    /** 项目负责人用户ID，工作台按此字段过滤当前用户项目 */
    private Long projectManagerId;

    /** 项目备注 */
    private String remark;

    /** 优先级（高/中/低） */
    private String priority;

    /** 项目描述/摘要 */
    private String description;

    /** 中标金额（万元），未中标时为空 */
    private java.math.BigDecimal bidAmount;

    /** 所属部门ID */
    private Long deptId;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public String getProjectCode()
    {
        return projectCode;
    }

    public void setProjectCode(String projectCode)
    {
        this.projectCode = projectCode;
    }

    public String getOwnerOrg()
    {
        return ownerOrg;
    }

    public void setOwnerOrg(String ownerOrg)
    {
        this.ownerOrg = ownerOrg;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getProgress()
    {
        return progress;
    }

    public void setProgress(Integer progress)
    {
        this.progress = progress;
    }

    public Date getDeadline()
    {
        return deadline;
    }

    public void setDeadline(Date deadline)
    {
        this.deadline = deadline;
    }

    public java.math.BigDecimal getBudget()
    {
        return budget;
    }

    public void setBudget(java.math.BigDecimal budget)
    {
        this.budget = budget;
    }

    public String getProjectType()
    {
        return projectType;
    }

    public void setProjectType(String projectType)
    {
        this.projectType = projectType;
    }

    public Long getProjectManagerId()
    {
        return projectManagerId;
    }

    public void setProjectManagerId(Long projectManagerId)
    {
        this.projectManagerId = projectManagerId;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getPriority()
    {
        return priority;
    }

    public void setPriority(String priority)
    {
        this.priority = priority;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public java.math.BigDecimal getBidAmount()
    {
        return bidAmount;
    }

    public void setBidAmount(java.math.BigDecimal bidAmount)
    {
        this.bidAmount = bidAmount;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    @Override
    public String toString()
    {
        return "BidProject{projectId=" + projectId
                + ", projectName='" + projectName + '\''
                + ", status='" + status + '\''
                + ", progress=" + progress
                + ", deadline=" + deadline
                + ", priority='" + priority + '\''
                + ", bidAmount=" + bidAmount
                + ", deptId=" + deptId + '}';
    }
}
