package com.ruoyi.system.component;

/**
 * AI 流式对话回调接口
 * 由编排服务实现，用于接收模型逐块输出
 */
public interface AiChatStreamCallback
{
    /**
     * 接收一块流式文本
     */
    void onChunk(String chunk) throws Exception;

    /**
     * 流式完成
     */
    void onComplete(String fullContent) throws Exception;

    /**
     * 流式失败
     */
    void onError(String message) throws Exception;
}
