package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 用户待办任务表 bid_todo_task
 * 聚合展示各业务模块分配给当前用户的待办事项
 * 系统当前无待办概念，此表为全新增加
 *
 * @author system
 */
public class BidTodoTask
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long taskId;

    /** 目标用户ID */
    private Long userId;

    /**
     * 任务类型
     * approval - 待审批
     * edit     - 待编辑
     * check    - 待检查
     * submit   - 待提交
     */
    private String taskType;

    /** 任务标题，最长100字符 */
    private String title;

    /** 来源业务ID（审批ID / 项目ID等），可为空 */
    private Long sourceId;

    /** 截止时间，超出此时间视为超时任务，前端红色标注 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date dueTime;

    /** 任务状态：0待处理，1已完成 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getTaskType()
    {
        return taskType;
    }

    public void setTaskType(String taskType)
    {
        this.taskType = taskType;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Long getSourceId()
    {
        return sourceId;
    }

    public void setSourceId(Long sourceId)
    {
        this.sourceId = sourceId;
    }

    public Date getDueTime()
    {
        return dueTime;
    }

    public void setDueTime(Date dueTime)
    {
        this.dueTime = dueTime;
    }

    public Integer getStatus()
    {
        return status;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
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
        return "BidTodoTask{taskId=" + taskId
                + ", userId=" + userId
                + ", taskType='" + taskType + '\''
                + ", title='" + title + '\''
                + ", status=" + status
                + ", dueTime=" + dueTime + '}';
    }
}
