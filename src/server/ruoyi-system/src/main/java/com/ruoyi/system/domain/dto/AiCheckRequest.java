package com.ruoyi.system.domain.dto;

/**
 * AI 文件智能检查请求 DTO
 * 用于编排层 executeCheck 入参封装
 */
public class AiCheckRequest
{
    /** 检查报告主键 */
    private Long checkReportId;

    /** 解析基准 ID */
    private Long parseResultId;

    /** 被检查的生成任务 ID */
    private Long generateTaskId;

    /** 投标文件 URL */
    private String bidFileUrl;

    /** 操作人 ID */
    private Long operatorId;

    public Long getCheckReportId()
    {
        return checkReportId;
    }

    public void setCheckReportId(Long checkReportId)
    {
        this.checkReportId = checkReportId;
    }

    public Long getParseResultId()
    {
        return parseResultId;
    }

    public void setParseResultId(Long parseResultId)
    {
        this.parseResultId = parseResultId;
    }

    public Long getGenerateTaskId()
    {
        return generateTaskId;
    }

    public void setGenerateTaskId(Long generateTaskId)
    {
        this.generateTaskId = generateTaskId;
    }

    public String getBidFileUrl()
    {
        return bidFileUrl;
    }

    public void setBidFileUrl(String bidFileUrl)
    {
        this.bidFileUrl = bidFileUrl;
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
