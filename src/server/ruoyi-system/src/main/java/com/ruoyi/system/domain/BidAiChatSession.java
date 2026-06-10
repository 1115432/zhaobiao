package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * 招标文件解析-AI助手会话表 bid_ai_chat_session
 * 记录用户在某项目下的对话会话及上下文模式、模型选择
 */
public class BidAiChatSession
{
    /** 主键ID（雪花算法） */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 关联投标项目ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long projectId;

    /** 所属用户ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /** 关联解析文件ID，全局对话时为NULL */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parseResultId;

    /** 上下文模式：file=当前解析文件，global=全局对话 */
    private String contextMode;

    /** 模型编码：deepseek/glm/kimi */
    private String modelCode;

    /** 会话标题，默认首条用户问题摘要 */
    private String title;

    /** 消息条数 */
    private Integer messageCount;

    /** 是否有效（逻辑删除） */
    private Integer isValid;

    /** 创建人 */
    private Long createUser;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新人 */
    private Long updateUser;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 租户ID */
    private Long tenantId;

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

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getParseResultId()
    {
        return parseResultId;
    }

    public void setParseResultId(Long parseResultId)
    {
        this.parseResultId = parseResultId;
    }

    public String getContextMode()
    {
        return contextMode;
    }

    public void setContextMode(String contextMode)
    {
        this.contextMode = contextMode;
    }

    public String getModelCode()
    {
        return modelCode;
    }

    public void setModelCode(String modelCode)
    {
        this.modelCode = modelCode;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Integer getMessageCount()
    {
        return messageCount;
    }

    public void setMessageCount(Integer messageCount)
    {
        this.messageCount = messageCount;
    }

    public Integer getIsValid()
    {
        return isValid;
    }

    public void setIsValid(Integer isValid)
    {
        this.isValid = isValid;
    }

    public Long getCreateUser()
    {
        return createUser;
    }

    public void setCreateUser(Long createUser)
    {
        this.createUser = createUser;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Long getUpdateUser()
    {
        return updateUser;
    }

    public void setUpdateUser(Long updateUser)
    {
        this.updateUser = updateUser;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public Long getTenantId()
    {
        return tenantId;
    }

    public void setTenantId(Long tenantId)
    {
        this.tenantId = tenantId;
    }
}
