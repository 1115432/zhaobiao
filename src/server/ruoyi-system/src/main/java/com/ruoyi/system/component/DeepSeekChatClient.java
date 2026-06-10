package com.ruoyi.system.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * DeepSeek 模型对话客户端
 * 调用 OpenAI 兼容流式 API，未配置 Key 时降级 Mock
 */
@Component
public class DeepSeekChatClient extends AbstractAiChatModelClient
{
    @Value("${ai.chat.deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${ai.chat.deepseek.api-key:}")
    private String apiKey;

    @Value("${ai.chat.deepseek.model:deepseek-chat}")
    private String remoteModel;

    /**
     * 返回模型编码 deepseek
     */
    @Override
    public String getModelCode()
    {
        return "deepseek";
    }

    @Override
    protected String getBaseUrl()
    {
        return baseUrl;
    }

    @Override
    protected String getApiKey()
    {
        return apiKey;
    }

    @Override
    protected String getRemoteModelName()
    {
        return remoteModel;
    }

    @Override
    protected String getDisplayName()
    {
        return "DeepSeek";
    }
}
