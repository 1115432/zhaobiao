package com.ruoyi.system.domain.dto;

/**
 * 参标决策请求 DTO
 * decision 取值：bid（决定参标）/ abandon（放弃参标）
 */
public class AiBidDecisionRequest
{
    /** 解析记录主键 */
    private Long parseResultId;

    /** 决策类型 bid/abandon */
    private String decision;

    /** 放弃原因（decision=abandon 时必填） */
    private String reason;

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

    public String getDecision()
    {
        return decision;
    }

    public void setDecision(String decision)
    {
        this.decision = decision;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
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
