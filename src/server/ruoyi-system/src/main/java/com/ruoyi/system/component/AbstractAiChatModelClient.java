package com.ruoyi.system.component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;

/**
 * AI 对话模型客户端抽象基类
 * 提供 Mock 流式模拟与 OpenAI 兼容 HTTP SSE 调用
 */
public abstract class AbstractAiChatModelClient implements IAiChatModelClient
{
    private static final Logger log = LoggerFactory.getLogger(AbstractAiChatModelClient.class);

    /** HTTP 客户端，复用连接 */
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    /**
     * 非流式对话补全：优先真实 API，未配置 API Key 时使用 Mock
     */
    @Override
    public String chatComplete(List<Map<String, String>> messages, String systemPrompt)
    {
        if (isApiConfigured())
        {
            return chatCompleteViaHttp(messages, systemPrompt);
        }
        String userQuestion = extractLastUserMessage(messages);
        return buildMockReply(userQuestion, systemPrompt);
    }

    /**
     * 流式对话入口：优先真实 API，未配置 API Key 时使用 Mock
     */
    @Override
    public void chatStream(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        if (isApiConfigured())
        {
            chatStreamViaHttp(messages, systemPrompt, callback, cancelled);
        }
        else
        {
            chatStreamMock(messages, systemPrompt, callback, cancelled);
        }
    }

    /**
     * 子类声明 model_code
     */
    @Override
    public abstract String getModelCode();

    /**
     * 子类声明 API Base URL
     */
    protected abstract String getBaseUrl();

    /**
     * 子类声明 API Key
     */
    protected abstract String getApiKey();

    /**
     * 子类声明远程模型名称
     */
    protected abstract String getRemoteModelName();

    /**
     * 子类声明 Mock 模式下展示用的模型标签
     */
    protected abstract String getDisplayName();

    /**
     * 判断是否已配置真实 API Key
     */
    protected boolean isApiConfigured()
    {
        return StringUtils.hasText(getApiKey());
    }

    /**
     * Mock 模式：模拟逐字流式输出，便于前端联调
     */
    protected void chatStreamMock(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        try
        {
            String userQuestion = extractLastUserMessage(messages);
            String reply = buildMockReply(userQuestion, systemPrompt);
            StringBuilder full = new StringBuilder();
            int step = Math.max(1, reply.length() / 20);
            for (int i = 0; i < reply.length(); i += step)
            {
                if (cancelled.get())
                {
                    callback.onComplete(full.toString());
                    return;
                }
                int end = Math.min(i + step, reply.length());
                String chunk = reply.substring(i, end);
                full.append(chunk);
                callback.onChunk(chunk);
                Thread.sleep(30L);
            }
            callback.onComplete(full.toString());
        }
        catch (Exception ex)
        {
            try
            {
                callback.onError(ex.getMessage());
            }
            catch (Exception ignored)
            {
                log.warn("Mock 流式回调失败", ignored);
            }
        }
    }

    /**
     * 真实 API：OpenAI 兼容非流式调用
     */
    protected String chatCompleteViaHttp(List<Map<String, String>> messages, String systemPrompt)
    {
        try
        {
            JSONObject body = buildRequestBody(messages, systemPrompt, false);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl().replaceAll("/$", "") + "/chat/completions"))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400)
            {
                throw new ServiceException("模型 API 调用失败：" + response.body());
            }
            JSONObject json = JSON.parseObject(response.body());
            JSONArray choices = json.getJSONArray("choices");
            if (choices == null || choices.isEmpty())
            {
                throw new ServiceException("模型 API 未返回有效内容");
            }
            JSONObject message = choices.getJSONObject(0).getJSONObject("message");
            if (message == null)
            {
                throw new ServiceException("模型 API 响应格式异常");
            }
            String content = message.getString("content");
            return content != null ? content : "";
        }
        catch (ServiceException ex)
        {
            throw ex;
        }
        catch (Exception ex)
        {
            log.error("非流式 API 调用异常 model={}", getModelCode(), ex);
            throw new ServiceException("模型服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 真实 API：OpenAI 兼容 SSE 流式调用
     */
    protected void chatStreamViaHttp(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        try
        {
            JSONObject body = buildRequestBody(messages, systemPrompt, true);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl().replaceAll("/$", "") + "/chat/completions"))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<java.io.InputStream> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400)
            {
                String err = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                throw new ServiceException("模型 API 调用失败：" + err);
            }
            StringBuilder full = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body(), StandardCharsets.UTF_8)))
            {
                String line;
                while ((line = reader.readLine()) != null)
                {
                    if (cancelled.get())
                    {
                        callback.onComplete(full.toString());
                        return;
                    }
                    if (!line.startsWith("data:"))
                    {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if ("[DONE]".equals(data))
                    {
                        break;
                    }
                    JSONObject json = JSON.parseObject(data);
                    JSONArray choices = json.getJSONArray("choices");
                    if (choices == null || choices.isEmpty())
                    {
                        continue;
                    }
                    JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                    if (delta == null)
                    {
                        continue;
                    }
                    String chunk = delta.getString("content");
                    if (chunk != null && !chunk.isEmpty())
                    {
                        full.append(chunk);
                        callback.onChunk(chunk);
                    }
                }
            }
            callback.onComplete(full.toString());
        }
        catch (ServiceException ex)
        {
            emitError(callback, ex.getMessage());
        }
        catch (Exception ex)
        {
            log.error("流式 API 调用异常 model={}", getModelCode(), ex);
            emitError(callback, "模型服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 组装 OpenAI 兼容请求体
     */
    protected JSONObject buildRequestBody(List<Map<String, String>> messages, String systemPrompt, boolean stream)
    {
        JSONObject body = new JSONObject();
        body.put("model", getRemoteModelName());
        body.put("stream", stream);
        body.put("temperature", 0.7);
        JSONArray msgArr = new JSONArray();
        if (StringUtils.hasText(systemPrompt))
        {
            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content", systemPrompt);
            msgArr.add(sys);
        }
        for (Map<String, String> msg : messages)
        {
            JSONObject item = new JSONObject();
            item.put("role", msg.get("role"));
            item.put("content", msg.get("content"));
            msgArr.add(item);
        }
        body.put("messages", msgArr);
        return body;
    }

    /**
     * 提取最后一条用户消息用于 Mock 回复
     */
    protected String extractLastUserMessage(List<Map<String, String>> messages)
    {
        for (int i = messages.size() - 1; i >= 0; i--)
        {
            Map<String, String> msg = messages.get(i);
            if ("user".equals(msg.get("role")))
            {
                return msg.get("content");
            }
        }
        return "";
    }

    /**
     * 构建 Mock 回复文本，融入解析/RAG 上下文摘要
     */
    protected String buildMockReply(String question, String systemPrompt)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(getDisplayName()).append("】");
        sb.append("针对您的问题「").append(question != null ? question : "").append("」，");
        sb.append("结合当前招标文件解析结果");
        if (systemPrompt != null && systemPrompt.contains("知识库片段"))
        {
            sb.append("及已挂载知识库检索内容");
        }
        sb.append("，分析如下：\n\n");
        sb.append("1. **要点解读**：根据解析摘要，请关注资质要求与评分权重。\n");
        sb.append("2. **风险提示**：若存在废标条款偏离，建议重点核查。\n");
        sb.append("3. **策略建议**：可结合历史项目经验优化投标方案。\n\n");
        sb.append("> 以上内容仅供参考，涉及参标决策、报价策略等关键事项时，请结合人工判断。");
        return sb.toString();
    }

    /**
     * 安全触发错误回调
     */
    private void emitError(AiChatStreamCallback callback, String message)
    {
        try
        {
            callback.onError(message);
        }
        catch (Exception ex)
        {
            log.warn("错误回调失败", ex);
        }
    }

    /**
     * 将历史消息转为 OpenAI 格式列表
     */
    public static List<Map<String, String>> toOpenAiMessages(List<Map<String, String>> source)
    {
        List<Map<String, String>> result = new ArrayList<>();
        if (source == null)
        {
            return result;
        }
        for (Map<String, String> msg : source)
        {
            Map<String, String> copy = new HashMap<>();
            copy.put("role", msg.get("role"));
            copy.put("content", msg.get("content"));
            result.add(copy);
        }
        return result;
    }
}
