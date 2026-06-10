package com.ruoyi.system.service;

import com.ruoyi.system.component.AiChatEventWriter;
import com.ruoyi.system.domain.BidAiChatSession;
import com.ruoyi.system.domain.dto.AiChatSendRequest;
import com.ruoyi.system.domain.dto.AiChatSessionDTO;

/**
 * AI 助手问答编排服务
 * 负责上下文组装、RAG 检索、模型流式调用与持久化
 */
public interface IAiChatOrchestratorService
{
    /**
     * 创建空白会话（含欢迎引导由前端或首条消息触发）
     */
    BidAiChatSession createSession(AiChatSessionDTO dto, Long userId);

    /**
     * SSE 流式发送消息并编排问答
     */
    void sendMessage(AiChatSendRequest request, Long userId, AiChatEventWriter eventWriter);

    /**
     * 中止指定流式任务，保留已生成内容
     */
    void stopGeneration(String taskId, Long userId);
}
