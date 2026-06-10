package com.ruoyi.system.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 月之暗面 Kimi 模型对话客户端
 */
@Component
public class KimiChatClient extends AbstractAiChatModelClient
{
    @Value("${ai.chat.kimi.base-url:https://api.moonshot.cn/v1}")
    private String baseUrl;

    @Value("${ai.chat.kimi.api-key:}")
    private String apiKey;

    @Value("${ai.chat.kimi.model:moonshot-v1-8k}")
    private String remoteModel;

    /**
     * 返回模型编码 kimi
     */
    @Override
    public String getModelCode()
    {
        return "kimi";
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
        return "Kimi（月之暗面）";
    }
}
