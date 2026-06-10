package com.ruoyi.system.domain.dto;

/**
 * AI 解析结构化结果 DTO
 * 由外部 AI 客户端解析后返回，供编排层落库
 */
public class AiParseResultDto
{
    /** 项目概况 */
    private String projectSummary;

    /** 资质要求 JSON */
    private String qualificationReq;

    /** 评分标准 JSON */
    private String scoringCriteria;

    /** 技术参数 JSON */
    private String technicalParams;

    /** 商务条款 JSON */
    private String commercialTerms;

    /** 工期要求 JSON */
    private String scheduleReq;

    /** AI 原始响应 JSON */
    private String rawAiResponse;

    /** RAG 上下文摘要 JSON */
    private String ragContext;

    public String getProjectSummary()
    {
        return projectSummary;
    }

    public void setProjectSummary(String projectSummary)
    {
        this.projectSummary = projectSummary;
    }

    public String getQualificationReq()
    {
        return qualificationReq;
    }

    public void setQualificationReq(String qualificationReq)
    {
        this.qualificationReq = qualificationReq;
    }

    public String getScoringCriteria()
    {
        return scoringCriteria;
    }

    public void setScoringCriteria(String scoringCriteria)
    {
        this.scoringCriteria = scoringCriteria;
    }

    public String getTechnicalParams()
    {
        return technicalParams;
    }

    public void setTechnicalParams(String technicalParams)
    {
        this.technicalParams = technicalParams;
    }

    public String getCommercialTerms()
    {
        return commercialTerms;
    }

    public void setCommercialTerms(String commercialTerms)
    {
        this.commercialTerms = commercialTerms;
    }

    public String getScheduleReq()
    {
        return scheduleReq;
    }

    public void setScheduleReq(String scheduleReq)
    {
        this.scheduleReq = scheduleReq;
    }

    public String getRawAiResponse()
    {
        return rawAiResponse;
    }

    public void setRawAiResponse(String rawAiResponse)
    {
        this.rawAiResponse = rawAiResponse;
    }

    public String getRagContext()
    {
        return ragContext;
    }

    public void setRagContext(String ragContext)
    {
        this.ragContext = ragContext;
    }
}
