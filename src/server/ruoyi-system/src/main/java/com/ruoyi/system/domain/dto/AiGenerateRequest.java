package com.ruoyi.system.domain.dto;

/**
 * AI 投标文件生成请求 DTO
 * 用于编排层 executeGenerate 入参封装
 */
public class AiGenerateRequest
{
    /** 生成任务主键 */
    private Long generateTaskId;

    /** 模板 ID */
    private Long templateId;

    /** 关联解析结果 ID */
    private Long parseResultId;

    /** 操作人 ID */
    private Long operatorId;

    public Long getGenerateTaskId()
    {
        return generateTaskId;
    }

    public void setGenerateTaskId(Long generateTaskId)
    {
        this.generateTaskId = generateTaskId;
    }

    public Long getTemplateId()
    {
        return templateId;
    }

    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    public Long getParseResultId()
    {
        return parseResultId;
    }

    public void setParseResultId(Long parseResultId)
    {
        this.parseResultId = parseResultId;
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
