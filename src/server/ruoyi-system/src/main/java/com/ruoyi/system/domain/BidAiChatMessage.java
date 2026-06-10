package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * 招标文件解析-AI助手消息表 bid_ai_chat_message
 * 记录会话内有序消息及模型标识、知识库引用
 */
public class BidAiChatMessage
{
    /** 主键ID（雪花算法） */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 所属会话ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long sessionId;

    /** 角色：user/assistant */
    private String role;

    /** 消息正文 */
    private String content;

    /** AI回复所用模型（assistant 时有值） */
    private String modelCode;

    /** 知识库引用JSON：[{kbName,sourceFile,snippet}] */
    private String ragRefs;

    /** 会话内消息序号，从1递增 */
    private Integer seqNo;

    /** 是否有效 */
    private Integer isValid;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getSessionId()
    {
        return sessionId;
    }

    public void setSessionId(Long sessionId)
    {
        this.sessionId = sessionId;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getModelCode()
    {
        return modelCode;
    }

    public void setModelCode(String modelCode)
    {
        this.modelCode = modelCode;
    }

    public String getRagRefs()
    {
        return ragRefs;
    }

    public void setRagRefs(String ragRefs)
    {
        this.ragRefs = ragRefs;
    }

    public Integer getSeqNo()
    {
        return seqNo;
    }

    public void setSeqNo(Integer seqNo)
    {
        this.seqNo = seqNo;
    }

    public Integer getIsValid()
    {
        return isValid;
    }

    public void setIsValid(Integer isValid)
    {
        this.isValid = isValid;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }
}
