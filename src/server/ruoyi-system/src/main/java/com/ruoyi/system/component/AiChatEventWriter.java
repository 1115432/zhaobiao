package com.ruoyi.system.component;

/**
 * AI 对话 SSE 事件写入器
 * 由 Controller 层适配 SseEmitter，避免 system 模块依赖 webmvc
 */
public interface AiChatEventWriter
{
    /**
     * 推送一条 SSE 数据
     */
    void sendEvent(String jsonData) throws Exception;

    /**
     * 正常结束流
     */
    void complete();

    /**
     * 异常结束流
     */
    void completeWithError(Throwable ex);
}
