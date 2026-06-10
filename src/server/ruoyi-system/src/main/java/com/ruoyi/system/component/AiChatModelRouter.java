package com.ruoyi.system.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;

/**
 * AI 对话模型路由器
 * 按 model_code 将请求分发至 DeepSeek / GLM / Kimi 客户端
 */
@Component
public class AiChatModelRouter
{
    /** model_code -> 客户端实例 */
    private final Map<String, IAiChatModelClient> clientMap = new HashMap<>();

    /**
     * 注入全部 IAiChatModelClient 实现并建立路由表
     */
    @Autowired
    public AiChatModelRouter(List<IAiChatModelClient> clients)
    {
        for (IAiChatModelClient client : clients)
        {
            clientMap.put(client.getModelCode(), client);
        }
    }

    /**
     * 根据 model_code 获取对应客户端
     */
    public IAiChatModelClient resolve(String modelCode)
    {
        String code = modelCode != null ? modelCode.trim().toLowerCase() : "deepseek";
        IAiChatModelClient client = clientMap.get(code);
        if (client == null)
        {
            throw new ServiceException("不支持的模型：" + modelCode);
        }
        return client;
    }
}
