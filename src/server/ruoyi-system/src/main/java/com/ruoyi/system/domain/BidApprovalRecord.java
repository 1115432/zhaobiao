package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 审批记录表 bid_approval_record
 * 存储每个审批节点的审批动作记录，实现审批意见留痕
 * 每个审批节点创建一条记录，审批人操作后更新action和comment
 *
 * @author system
 */
public class BidApprovalRecord
{
    /** 主键ID */
    private Long id;

    /** 关联审批流程ID */
    private Long flowId;

    /** 节点序号 */
    private Integer nodeOrder;

    /** 节点名称 */
    private String nodeName;

    /** 审批人用户ID */
    private Long approverId;

    /** 审批人姓名 */
    private String approverName;

    /** 审批动作：pass通过/reject退回/recall撤回 */
    private String action;

    /** 审批意见 */
    private String comment;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actionTime;

    /** 是否已催办：0未催办 1已催办 */
    private Integer timeoutReminded;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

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

    /** 获取关联审批流程ID */
    public Long getFlowId()
    {
        return flowId;
    }

    /** 设置关联审批流程ID */
    public void setFlowId(Long flowId)
    {
        this.flowId = flowId;
    }

    /** 获取节点序号 */
    public Integer getNodeOrder()
    {
        return nodeOrder;
    }

    /** 设置节点序号 */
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

    /** 获取审批人用户ID */
    public Long getApproverId()
    {
        return approverId;
    }

    /** 设置审批人用户ID */
    public void setApproverId(Long approverId)
    {
        this.approverId = approverId;
    }

    /** 获取审批人姓名 */
    public String getApproverName()
    {
        return approverName;
    }

    /** 设置审批人姓名 */
    public void setApproverName(String approverName)
    {
        this.approverName = approverName;
    }

    /** 获取审批动作 */
    public String getAction()
    {
        return action;
    }

    /** 设置审批动作 */
    public void setAction(String action)
    {
        this.action = action;
    }

    /** 获取审批意见 */
    public String getComment()
    {
        return comment;
    }

    /** 设置审批意见 */
    public void setComment(String comment)
    {
        this.comment = comment;
    }

    /** 获取审批时间 */
    public Date getActionTime()
    {
        return actionTime;
    }

    /** 设置审批时间 */
    public void setActionTime(Date actionTime)
    {
        this.actionTime = actionTime;
    }

    /** 获取是否已催办 */
    public Integer getTimeoutReminded()
    {
        return timeoutReminded;
    }

    /** 设置是否已催办 */
    public void setTimeoutReminded(Integer timeoutReminded)
    {
        this.timeoutReminded = timeoutReminded;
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

    @Override
    public String toString()
    {
        return "BidApprovalRecord{id=" + id
                + ", flowId=" + flowId
                + ", nodeOrder=" + nodeOrder
                + ", approverId=" + approverId
                + ", action='" + action + '\'' + '}';
    }
}
