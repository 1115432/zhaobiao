package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 审批节点模板表 bid_approval_node_template
 * 定义审批流程的各审批节点，按node_order顺序执行
 * 支持三种审批人类型：指定用户、指定角色、部门负责人
 *
 * @author system
 */
public class BidApprovalNodeTemplate
{
    /** 主键ID */
    private Long id;

    /** 关联模板ID */
    private Long templateId;

    /** 节点顺序（从1开始） */
    private Integer nodeOrder;

    /** 节点名称 */
    private String nodeName;

    /** 审批人类型：user指定用户/role指定角色/dept_head部门负责人 */
    private String approverType;

    /** 审批人ID（用户ID/角色ID/部门ID） */
    private Long approverId;

    /** 超时时间（小时），null不限 */
    private Integer timeoutHours;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 审批人姓名（关联查询，非表字段） */
    private String approverName;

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

    /** 获取节点顺序 */
    public Integer getNodeOrder()
    {
        return nodeOrder;
    }

    /** 设置节点顺序 */
    public void setNodeOrder(Integer nodeOrder)
    {
        this.nodeOrder = nodeOrder;
    }

    /** 获取节点名称 */
    public String getNodeName()
    {
        return nodeName;
    }

    /** 设置节点名称 */
    public void setNodeName(String nodeName)
    {
        this.nodeName = nodeName;
    }

    /** 获取审批人类型 */
    public String getApproverType()
    {
        return approverType;
    }

    /** 设置审批人类型 */
    public void setApproverType(String approverType)
    {
        this.approverType = approverType;
    }

    /** 获取审批人ID */
    public Long getApproverId()
    {
        return approverId;
    }

    /** 设置审批人ID */
    public void setApproverId(Long approverId)
    {
        this.approverId = approverId;
    }

    /** 获取超时时间 */
    public Integer getTimeoutHours()
    {
        return timeoutHours;
    }

    /** 设置超时时间 */
    public void setTimeoutHours(Integer timeoutHours)
    {
        this.timeoutHours = timeoutHours;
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

    /** 获取审批人姓名（关联查询） */
    public String getApproverName()
    {
        return approverName;
    }

    /** 设置审批人姓名（关联查询） */
    public void setApproverName(String approverName)
    {
        this.approverName = approverName;
    }

    @Override
    public String toString()
    {
        return "BidApprovalNodeTemplate{id=" + id
                + ", templateId=" + templateId
                + ", nodeOrder=" + nodeOrder
                + ", nodeName='" + nodeName + '\''
                + ", approverType='" + approverType + '\'' + '}';
    }
}
