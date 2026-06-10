package com.ruoyi.system.domain.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * AI 助手发送消息请求体
 * 用于 SSE 流式问答入口
 */
public class AiChatSendRequest
{
    /** 会话ID，为空时自动创建新会话 */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long sessionId;

    /** 关联投标项目ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long projectId;

    /** 关联解析文件ID，global 模式可为空 */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parseResultId;

    /** 上下文模式：file / global */
    private String contextMode;

    /** 模型编码：deepseek / glm / kimi */
    private String modelCode;

    /** 用户提问内容 */
    private String content;

    public Long getSessionId()
    {
        return sessionId;
    }

    public void setSessionId(Long sessionId)
    {
        this.sessionId = sessionId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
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

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }
}
