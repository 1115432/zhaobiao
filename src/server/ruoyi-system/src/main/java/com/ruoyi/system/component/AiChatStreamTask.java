package com.ruoyi.system.component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 流式生成任务句柄
 * 注册于内存 Map，供 stop 接口中止
 */
public class AiChatStreamTask
{
    /** 任务唯一标识 */
    private final String taskId;

    /** 所属用户，防止越权中止 */
    private final Long userId;

    /** 中止标记 */
    private final AtomicBoolean cancelled;

    /** SSE 事件写入器 */
    private final AiChatEventWriter eventWriter;

    /** 已累积的 assistant 内容 */
    private final StringBuilder contentBuffer;

    public AiChatStreamTask(String taskId, Long userId, AiChatEventWriter eventWriter)
    {
        this.taskId = taskId;
        this.userId = userId;
        this.eventWriter = eventWriter;
        this.cancelled = new AtomicBoolean(false);
        this.contentBuffer = new StringBuilder();
    }

    public String getTaskId()
    {
        return taskId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public AtomicBoolean getCancelled()
    {
        return cancelled;
    }

    public AiChatEventWriter getEventWriter()
    {
        return eventWriter;
    }

    public StringBuilder getContentBuffer()
    {
        return contentBuffer;
    }

    /**
     * 标记任务已中止
     */
    public void cancel()
    {
        cancelled.set(true);
    }
}
