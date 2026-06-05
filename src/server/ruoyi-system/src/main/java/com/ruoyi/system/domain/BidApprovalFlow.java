package com.ruoyi.system.domain;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 审批流程实例表 bid_approval_flow
 * 存储每次发起的审批流程实例，关联模板和文档
 * 状态流转：审批中(0) → 已通过(1) / 已退回(2) / 已撤回(3)
 *
 * @author system
 */
public class BidApprovalFlow
{
    /** 主键ID */
    private Long id;

    /** 审批单号（SP-年份-序号） */
    private String flowNo;

    /** 关联模板ID */
    private Long templateId;

    /** 审批标题 */
    private String title;

    /** 审批说明 */
    private String description;

    /** 关联文档标识 */
    private String docName;

    /** 关联项目ID */
    private Long projectId;

    /** 发起人用户ID */
    private Long applicantId;

    /** 发起人姓名 */
    private String applicantName;

    /** 当前节点序号 */
    private Integer currentNode;

    /** 状态：0审批中 1已通过 2已退回 3已撤回 */
    private Integer status;

    /** 加急标志：0普通 1加急 */
    private Integer urgentFlag;

    /** 发起时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 项目名称（关联查询，非表字段） */
    private String projectName;

    /** 审批记录列表（关联查询，非表字段） */
    private List<BidApprovalRecord> records;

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

    /** 获取审批单号 */
    public String getFlowNo()
    {
        return flowNo;
    }

    /** 设置审批单号 */
    public void setFlowNo(String flowNo)
    {
        this.flowNo = flowNo;
    }

    /** 获取关联模板ID */
    public Long getTemplateId()
    {
        return templateId;
    }

    /** 设置关联模板ID */
    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    /** 获取审批标题 */
    public String getTitle()
    {
        return title;
    }

    /** 设置审批标题 */
    public void setTitle(String title)
    {
        this.title = title;
    }

    /** 获取审批说明 */
    public String getDescription()
    {
        return description;
    }

    /** 设置审批说明 */
    public void setDescription(String description)
    {
        this.description = description;
    }

    /** 获取关联文档标识 */
    public String getDocName()
    {
        return docName;
    }

    /** 设置关联文档标识 */
    public void setDocName(String docName)
    {
        this.docName = docName;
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

    /** 获取发起人用户ID */
    public Long getApplicantId()
    {
        return applicantId;
    }

    /** 设置发起人用户ID */
    public void setApplicantId(Long applicantId)
    {
        this.applicantId = applicantId;
    }

    /** 获取发起人姓名 */
    public String getApplicantName()
    {
        return applicantName;
    }

    /** 设置发起人姓名 */
    public void setApplicantName(String applicantName)
    {
        this.applicantName = applicantName;
    }

    /** 获取当前节点序号 */
    public Integer getCurrentNode()
    {
        return currentNode;
    }

    /** 设置当前节点序号 */
    public void setCurrentNode(Integer currentNode)
    {
        this.currentNode = currentNode;
    }

    /** 获取审批状态 */
    public Integer getStatus()
    {
        return status;
    }

    /** 设置审批状态 */
    public void setStatus(Integer status)
    {
        this.status = status;
    }

    /** 获取加急标志 */
    public Integer getUrgentFlag()
    {
        return urgentFlag;
    }

    /** 设置加急标志 */
    public void setUrgentFlag(Integer urgentFlag)
    {
        this.urgentFlag = urgentFlag;
    }

    /** 获取发起时间 */
    public Date getCreateTime()
    {
        return createTime;
    }

    /** 设置发起时间 */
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

    /** 获取审批记录列表（关联查询） */
    public List<BidApprovalRecord> getRecords()
    {
        return records;
    }

    /** 设置审批记录列表（关联查询） */
    public void setRecords(List<BidApprovalRecord> records)
    {
        this.records = records;
    }

    @Override
    public String toString()
    {
        return "BidApprovalFlow{id=" + id
                + ", flowNo='" + flowNo + '\''
                + ", title='" + title + '\''
                + ", status=" + status
                + ", currentNode=" + currentNode + '}';
    }
}
