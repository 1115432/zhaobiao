package com.ruoyi.system.domain.dto;

/**
 * AI 助手中止流式生成请求体
 */
public class AiChatStopRequest
{
    /** 流式任务ID，由 send 接口首条 SSE 事件返回 */
    private String taskId;

    public String getTaskId()
    {
        return taskId;
    }

    public void setTaskId(String taskId)
    {
        this.taskId = taskId;
    }
}
