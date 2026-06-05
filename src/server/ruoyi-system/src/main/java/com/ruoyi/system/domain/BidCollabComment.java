package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 协同批注表 bid_collab_comment
 * 存储文档评论/批注数据，支持嵌套回复
 * 通过doc_name关联协同文档，通过parent_id实现嵌套回复
 *
 * @author system
 */
public class BidCollabComment
{
    /** 主键ID */
    private Long id;

    /** 文档唯一标识 */
    private String docName;

    /** 批注人用户ID */
    private Long userId;

    /** 批注人姓名 */
    private String userName;

    /** 批注内容 */
    private String content;

    /** 状态：0待解决 1已解决 */
    private Integer status;

    /** 锚定位置（Quill index） */
    private Integer anchorIndex;

    /** 锚定范围长度 */
    private Integer anchorLength;

    /** 父批注ID（用于回复） */
    private Long parentId;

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

    /** 获取批注人用户ID */
    public Long getUserId()
    {
        return userId;
    }

    /** 设置批注人用户ID */
    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    /** 获取批注人姓名 */
    public String getUserName()
    {
        return userName;
    }

    /** 设置批注人姓名 */
    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    /** 获取批注内容 */
    public String getContent()
    {
        return content;
    }

    /** 设置批注内容 */
    public void setContent(String content)
    {
        this.content = content;
    }

    /** 获取批注状态 */
    public Integer getStatus()
    {
        return status;
    }

    /** 设置批注状态 */
    public void setStatus(Integer status)
    {
        this.status = status;
    }

    /** 获取锚定位置 */
    public Integer getAnchorIndex()
    {
        return anchorIndex;
    }

    /** 设置锚定位置 */
    public void setAnchorIndex(Integer anchorIndex)
    {
        this.anchorIndex = anchorIndex;
    }

    /** 获取锚定范围长度 */
    public Integer getAnchorLength()
    {
        return anchorLength;
    }

    /** 设置锚定范围长度 */
    public void setAnchorLength(Integer anchorLength)
    {
        this.anchorLength = anchorLength;
    }

    /** 获取父批注ID */
    public Long getParentId()
    {
        return parentId;
    }

    /** 设置父批注ID */
    public void setParentId(Long parentId)
    {
        this.parentId = parentId;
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
        return "BidCollabComment{id=" + id
                + ", docName='" + docName + '\''
                + ", userId=" + userId
                + ", status=" + status + '}';
    }
}
