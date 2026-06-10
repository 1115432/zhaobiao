package com.ruoyi.system.component;

import java.util.List;
import java.util.Map;

/**
 * AI 对话模型客户端统一接口
 * 各模型实现类负责 OpenAI 兼容流式调用或 Mock 模拟
 */
public interface IAiChatModelClient
{
    /**
     * 返回本客户端支持的 model_code
     */
    String getModelCode();

    /**
     * 流式对话生成
     *
     * @param messages     多轮对话历史（OpenAI 格式 role/content）
     * @param systemPrompt 业务 System Prompt
     * @param callback     流式回调，逐块推送文本
     * @param cancelled    外部中止标记，为 true 时停止生成
     */
    void chatStream(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, java.util.concurrent.atomic.AtomicBoolean cancelled);

    /**
     * 非流式对话补全，用于结构化解析等场景
     *
     * @param messages     多轮对话历史
     * @param systemPrompt 业务 System Prompt
     * @return 模型完整回复文本
     */
    String chatComplete(List<Map<String, String>> messages, String systemPrompt);
}
