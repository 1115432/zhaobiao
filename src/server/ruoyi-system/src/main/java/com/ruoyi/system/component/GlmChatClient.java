package com.ruoyi.system.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 智谱 GLM 模型对话客户端
 */
@Component
public class GlmChatClient extends AbstractAiChatModelClient
{
    @Value("${ai.chat.glm.base-url:https://open.bigmodel.cn/api/paas/v4}")
    private String baseUrl;

    @Value("${ai.chat.glm.api-key:}")
    private String apiKey;

    @Value("${ai.chat.glm.model:glm-4-flash}")
    private String remoteModel;

    /**
     * 返回模型编码 glm
     */
    @Override
    public String getModelCode()
    {
        return "glm";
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
        return "GLM（智谱）";
    }
}
