package com.ruoyi.system.domain.dto;

/**
 * AI 招标文件解析请求 DTO
 * 用于编排层 executeParse 入参封装
 */
public class AiParseRequest
{
    /** 解析记录主键 */
    private Long parseResultId;

    /** 关联项目 ID */
    private Long projectId;

    /** 招标文件 URL */
    private String fileUrl;

    /** 操作人 ID */
    private Long operatorId;

    public Long getParseResultId()
    {
        return parseResultId;
    }

    public void setParseResultId(Long parseResultId)
    {
        this.parseResultId = parseResultId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getFileUrl()
    {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl)
    {
        this.fileUrl = fileUrl;
    }

    public Long getOperatorId()
    {
        return operatorId;
    }

    public void setOperatorId(Long operatorId)
    {
        this.operatorId = operatorId;
    }
}
