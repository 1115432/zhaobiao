package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 项目状态变更记录表 bid_project_status_log
 * 记录项目从创建到归档的完整状态变化历史
 * BidProject 仅保存当前状态，此表提供变更追溯能力
 *
 * @author system
 */
public class BidProjectStatusLog
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 项目ID，关联 bid_project.project_id */
    private Long projectId;

    /** 变更前状态，新建项目时为空 */
    private String fromStatus;

    /** 变更后状态 */
    private String toStatus;

    /** 操作人ID，关联 sys_user.user_id */
    private Long operatorId;

    /** 变更原因，最长500字符 */
    private String reason;

    /** 变更时间，默认当前时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // 扩展字段（非数据库列，用于关联查询展示）
    // ============================================================

    /** 操作人名称（关联 sys_user 查询） */
    private String operatorName;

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

    public String getFromStatus()
    {
        return fromStatus;
    }

    public void setFromStatus(String fromStatus)
    {
        this.fromStatus = fromStatus;
    }

    public String getToStatus()
    {
        return toStatus;
    }

    public void setToStatus(String toStatus)
    {
        this.toStatus = toStatus;
    }

    public Long getOperatorId()
    {
        return operatorId;
    }

    public void setOperatorId(Long operatorId)
    {
        this.operatorId = operatorId;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public String getOperatorName()
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    @Override
    public String toString()
    {
        return "BidProjectStatusLog{id=" + id
                + ", projectId=" + projectId
                + ", fromStatus='" + fromStatus + '\''
                + ", toStatus='" + toStatus + '\''
                + ", operatorId=" + operatorId
                + ", reason='" + reason + '\''
                + ", createTime=" + createTime + '}';
    }
}
