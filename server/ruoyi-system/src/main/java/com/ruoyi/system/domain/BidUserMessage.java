package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 用户业务消息表 bid_user_message
 * 承载审批通知、审批结果通知、截止预警、协同任务四类业务事件消息
 * 系统公告仍使用原 sys_notice 表，二者并行
 *
 * @author system
 */
public class BidUserMessage
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long messageId;

    /** 目标用户ID */
    private Long userId;

    /**
     * 消息类型
     * approval        - 审批通知（发起人指定用户为审批人时）
     * approval_result - 审批结果通知（审批完成后回调发起人）
     * deadline        - 截止预警（定时任务扫描到期触发）
     * collab          - 协同任务通知（@ 用户或分配任务时）
     * system          - 系统通知（沿用 sys_notice）
     */
    private String messageType;

    /** 消息标题，最长100字符 */
    private String title;

    /** 消息正文，支持HTML片段 */
    private String content;

    /** 来源业务ID（审批ID / 项目ID等） */
    private Long sourceId;

    /** 来源类型（approval / project / collab） */
    private String sourceType;

    /** 发送人或来源描述 */
    private String sender;

    /** 是否已读：0未读，1已读 */
    @JsonProperty("isRead")
    private Integer isRead;

    /** 阅读时间，标记已读时更新 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getMessageId()
    {
        return messageId;
    }

    public void setMessageId(Long messageId)
    {
        this.messageId = messageId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getMessageType()
    {
        return messageType;
    }

    public void setMessageType(String messageType)
    {
        this.messageType = messageType;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public Long getSourceId()
    {
        return sourceId;
    }

    public void setSourceId(Long sourceId)
    {
        this.sourceId = sourceId;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
    }

    public String getSender()
    {
        return sender;
    }

    public void setSender(String sender)
    {
        this.sender = sender;
    }

    public Integer getIsRead()
    {
        return isRead;
    }

    public void setIsRead(Integer isRead)
    {
        this.isRead = isRead;
    }

    public Date getReadTime()
    {
        return readTime;
    }

    public void setReadTime(Date readTime)
    {
        this.readTime = readTime;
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
        return "BidUserMessage{messageId=" + messageId
                + ", userId=" + userId
                + ", messageType='" + messageType + '\''
                + ", title='" + title + '\''
                + ", isRead=" + isRead
                + ", createTime=" + createTime + '}';
    }
}
