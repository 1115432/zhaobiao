package com.ai.parse.service.impl;

import com.ai.parse.service.DeepSeekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * DeepSeek AI服务实现类
 * 使用OkHttp调用DeepSeek API，支持多轮对话
 * 参考demo/app.py中的chat函数逻辑
 */
@Service
public class DeepSeekServiceImpl implements DeepSeekService {

    /** DeepSeek API基础URL */
    @Value("${deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    /** 默认API密钥 */
    @Value("${deepseek.api-key:}")
    private String defaultApiKey;

    /** 默认模型 */
    @Value("${deepseek.model:deepseek-chat}")
    private String defaultModel;

    /** 默认温度参数 */
    @Value("${deepseek.temperature:0.7}")
    private Double defaultTemperature;

    /** 默认最大token数 */
    @Value("${deepseek.max-tokens:4096}")
    private Integer defaultMaxTokens;

    /** 请求超时时间（秒） */
    @Value("${deepseek.timeout:1200}")
    private Integer timeout;

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** OkHttp客户端（复用连接池，避免每次请求新建） */
    private volatile OkHttpClient okHttpClient;

    /**
     * 获取或创建OkHttp客户端（懒加载单例）
     * @return OkHttp客户端实例
     */
    private OkHttpClient getOkHttpClient() {
        if (okHttpClient == null) {
            synchronized (this) {
                if (okHttpClient == null) {
                    okHttpClient = new OkHttpClient.Builder()
                            .connectTimeout(timeout, TimeUnit.SECONDS)
                            .readTimeout(timeout, TimeUnit.SECONDS)
                            .writeTimeout(timeout, TimeUnit.SECONDS)
                            .build();
                }
            }
        }
        return okHttpClient;
    }

    /**
     * 调用DeepSeek对话接口
     * 发送消息列表到DeepSeek API，提取AI回复内容
     * @param messages 消息列表
     * @param apiKey API密钥
     * @param model 模型名称
     * @param temperature 温度参数
     * @param maxTokens 最大token数
     * @return AI回复的文本内容
     */
    @Override
    public String chat(List<Map<String, String>> messages, String apiKey, String model,
                       Double temperature, Integer maxTokens) {
        String rawResponse = chatRaw(messages, apiKey, model, temperature, maxTokens);
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null) {
                    JsonNode content = message.get("content");
                    if (content != null) {
                        return content.asText();
                    }
                }
            }
            throw new RuntimeException("DeepSeek API返回格式异常: " + rawResponse);
        } catch (IOException e) {
            throw new RuntimeException("解析DeepSeek响应失败: " + e.getMessage());
        }
    }

    /**
     * 调用DeepSeek对话接口（返回原始JSON）
     * 构建请求体，发送HTTP POST请求到DeepSeek API
     * @param messages 消息列表
     * @param apiKey API密钥
     * @param model 模型名称
     * @param temperature 温度参数
     * @param maxTokens 最大token数
     * @return 完整的API响应JSON字符串
     */
    @Override
    public String chatRaw(List<Map<String, String>> messages, String apiKey, String model,
                          Double temperature, Integer maxTokens) {
        /* 使用传入参数或默认配置 */
        String effectiveApiKey = (apiKey != null && !apiKey.trim().isEmpty()) ? apiKey.trim() : defaultApiKey;
        String effectiveModel = (model != null && !model.trim().isEmpty()) ? model.trim() : defaultModel;
        Double effectiveTemperature = (temperature != null) ? temperature : defaultTemperature;
        Integer effectiveMaxTokens = (maxTokens != null) ? maxTokens : defaultMaxTokens;

        /* 校验API Key */
        if (effectiveApiKey.isEmpty()) {
            throw new RuntimeException("请提供DeepSeek API Key");
        }

        /* 构建请求URL */
        String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";

        /* 构建请求体JSON */
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", effectiveModel);
        requestBody.put("messages", messages);
        requestBody.put("temperature", effectiveTemperature);
        requestBody.put("max_tokens", effectiveMaxTokens);

        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(requestBody);
        } catch (IOException e) {
            throw new RuntimeException("构建请求体失败: " + e.getMessage());
        }

        /* 构建HTTP请求 */
        OkHttpClient client = getOkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + effectiveApiKey)
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        /* 执行请求并获取响应 */
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new RuntimeException("DeepSeek API调用失败(HTTP " + response.code() + "): " + responseBody);
            }
            return responseBody;
        } catch (IOException e) {
            throw new RuntimeException("DeepSeek API请求异常: " + e.getMessage());
        }
    }

    /**
     * 调用DeepSeek对话接口（支持Function Calling）
     * 等价于 chatWithTools(messages, tools, "auto")
     */
    @Override
    public JsonNode chatWithTools(List<Map<String, Object>> messages, List<Map<String, Object>> tools) {
        return chatWithTools(messages, tools, "auto");
    }

    /**
     * 调用DeepSeek对话接口（支持Function Calling，并允许显式指定 tool_choice）
     * 构建 messages + tools + tool_choice 请求体，返回完整的 assistant message 节点
     * @param toolChoice 透传给 DeepSeek API 的 tool_choice 字段（"auto"/"required"/"none"/{type,function:{name}}）
     */
    @Override
    public JsonNode chatWithTools(List<Map<String, Object>> messages, List<Map<String, Object>> tools, Object toolChoice) {
        if (defaultApiKey == null || defaultApiKey.isEmpty()) {
            throw new RuntimeException("请提供DeepSeek API Key");
        }
        String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";

        /* 构建请求体 */
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", defaultModel);
        requestBody.put("messages", messages);
        requestBody.put("temperature", defaultTemperature);
        requestBody.put("max_tokens", defaultMaxTokens);
        if (tools != null && !tools.isEmpty()) {
            requestBody.put("tools", tools);
            requestBody.put("tool_choice", toolChoice != null ? toolChoice : "auto");
        }

        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(requestBody);
        } catch (IOException e) {
            throw new RuntimeException("构建请求体失败: " + e.getMessage());
        }

        OkHttpClient client = getOkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + defaultApiKey)
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new RuntimeException("DeepSeek API调用失败(HTTP " + response.code() + "): " + responseBody);
            }
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null) return message;
            }
            throw new RuntimeException("DeepSeek API返回格式异常: " + responseBody);
        } catch (IOException e) {
            throw new RuntimeException("DeepSeek API请求异常: " + e.getMessage());
        }
    }
}
