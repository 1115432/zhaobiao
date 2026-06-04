package com.ruoyi.system.domain.vo;

/**
 * 模板状态切换请求
 */
public class TemplateStatusRequest
{
    /** 目标状态：ENABLED / DISABLED */
    private String status;

    /** 停用原因或备注信息（可选） */
    private String reason;

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }
}
