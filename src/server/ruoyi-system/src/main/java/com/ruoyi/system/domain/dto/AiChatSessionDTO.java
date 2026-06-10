package com.ruoyi.system.domain.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * AI 助手会话创建/重命名请求体
 */
public class AiChatSessionDTO
{
    /** 关联投标项目ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long projectId;

    /** 关联解析文件ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parseResultId;

    /** 上下文模式：file / global */
    private String contextMode;

    /** 模型编码 */
    private String modelCode;

    /** 会话标题（重命名时使用） */
    private String title;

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

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }
}
