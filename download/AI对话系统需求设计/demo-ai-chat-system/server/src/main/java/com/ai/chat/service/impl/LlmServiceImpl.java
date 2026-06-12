package com.ai.chat.service.impl;

import com.ai.chat.entity.AiMessage;
import com.ai.chat.mcp.McpManager;
import com.ai.chat.service.LlmService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * LLM大语言模型服务实现
 * 
 * 使用OkHttp调用DeepSeek/GLM/Kimi的OpenAI兼容API。
 * 三个模型使用不同的base_url和api_key，请求格式统一。
 * 
 * MCP工具调用循环逻辑：
 * - LLM返回tool_calls时，逐个调用MCP工具
 * - 将工具结果以role=tool回传给LLM
 * - 循环直至LLM返回纯文字回复（无tool_calls）
 * - 最多循环20轮，防止无限循环
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {

    /** JSON序列化器 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** OkHttp客户端（懒加载单例，复用连接池） */
    private volatile OkHttpClient httpClient;

    /** DeepSeek配置 */
    @Value("${llm.models.deepseek.base-url:https://api.deepseek.com}")
    private String deepseekBaseUrl;

    @Value("${llm.models.deepseek.api-key:}")
    private String deepseekApiKey;

    @Value("${llm.models.deepseek.model:deepseek-chat}")
    private String deepseekModel;

    /** GLM配置 */
    @Value("${llm.models.glm.base-url:https://open.bigmodel.cn/api/paas}")
    private String glmBaseUrl;

    @Value("${llm.models.glm.api-key:}")
    private String glmApiKey;

    @Value("${llm.models.glm.model:glm-4}")
    private String glmModel;

    /** Kimi配置 */
    @Value("${llm.models.kimi.base-url:https://api.moonshot.cn}")
    private String kimiBaseUrl;

    @Value("${llm.models.kimi.api-key:}")
    private String kimiApiKey;

    @Value("${llm.models.kimi.model:moonshot-v1-8k}")
    private String kimiModel;

    /**
     * 获取OkHttp客户端（懒加载单例模式）
     * 复用连接池，避免每次请求新建客户端
     * @return OkHttpClient实例
     */
    private OkHttpClient getHttpClient() {
        if (httpClient == null) {
            synchronized (this) {
                if (httpClient == null) {
                    httpClient = new OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(120, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .build();
                }
            }
        }
        return httpClient;
    }

    /**
     * 根据模型标识获取模型配置
     * @param modelKey 模型标识(deepseek/glm/kimi)
     * @return 配置Map，包含baseUrl、apiKey、model
     */
    private Map<String, String> getModelConfig(String modelKey) {
        switch (modelKey) {
            case "deepseek":
                return Map.of("baseUrl", deepseekBaseUrl, "apiKey", deepseekApiKey, "model", deepseekModel);
            case "glm":
                return Map.of("baseUrl", glmBaseUrl, "apiKey", glmApiKey, "model", glmModel);
            case "kimi":
                return Map.of("baseUrl", kimiBaseUrl, "apiKey", kimiApiKey, "model", kimiModel);
            default:
                throw new RuntimeException("不支持的模型标识: " + modelKey);
        }
    }

    /**
     * 发送消息到LLM并获取回复（含MCP工具调用循环）
     * 
     * 核心流程：
     * 1. 将AiMessage列表转换为API格式的messages数组
     * 2. 添加系统提示词（规则+技能）
     * 3. 循环调用LLM API：
     *    - 若返回tool_calls，执行MCP工具，将结果回传
     *    - 若返回纯文字，结束循环
     * 4. 返回消息增量列表
     * 
     * @param modelKey 模型标识
     * @param messages 对话上下文
     * @param systemPrompt 系统提示词
     * @param toolDefs MCP工具定义
     * @param mcpManager MCP管理器
     * @return 消息增量列表
     */
    @Override
    public List<AiMessage> chatWithToolLoop(String modelKey, List<AiMessage> messages,
                                             String systemPrompt, List<Map<String, Object>> toolDefs,
                                             McpManager mcpManager) {
        Map<String, String> config = getModelConfig(modelKey);
        List<Map<String, Object>> apiMessages = new ArrayList<>();

        // 添加系统提示词
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            apiMessages.add(Map.of("role", "system", "content", systemPrompt));
        }

        // 转换历史消息为API格式
        for (AiMessage msg : messages) {
            Map<String, Object> apiMsg = new LinkedHashMap<>();
            apiMsg.put("role", msg.getRole());
            apiMsg.put("content", msg.getContent() != null ? msg.getContent() : "");
            // tool角色需要tool_call_id
            if ("tool".equals(msg.getRole()) && msg.getToolCallId() != null) {
                apiMsg.put("tool_call_id", msg.getToolCallId());
            }
            // assistant角色如果有tool_calls，需要还原
            if ("assistant".equals(msg.getRole()) && msg.getToolCalls() != null && !msg.getToolCalls().isBlank()) {
                try {
                    List<?> tcList = MAPPER.readValue(msg.getToolCalls(), new TypeReference<List<Map<String, Object>>>() {});
                    apiMsg.put("tool_calls", tcList);
                } catch (Exception e) {
                    log.warn("解析tool_calls失败: {}", e.getMessage());
                }
            }
            apiMessages.add(apiMsg);
        }

        List<AiMessage> deltaMessages = new ArrayList<>();
        int maxRounds = 20; // 最大工具调用轮次

        for (int round = 0; round < maxRounds; round++) {
            // 构建请求体
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", config.get("model"));
            payload.put("messages", apiMessages);
            payload.put("temperature", 0.7);
            payload.put("max_tokens", 4096);

            // 添加MCP工具定义
            if (toolDefs != null && !toolDefs.isEmpty()) {
                payload.put("tools", toolDefs);
                payload.put("tool_choice", "auto");
            }

            // 调用LLM API
            JsonNode response = callLlmApi(config.get("baseUrl"), config.get("apiKey"), payload);
            JsonNode choicesNode = response.get("choices");
            if (choicesNode == null || choicesNode.isEmpty()) {
                throw new RuntimeException("LLM API返回异常: 无choices字段, response=" + response);
            }
            JsonNode choice = choicesNode.get(0);
            JsonNode message = choice.get("message");
            if (message == null) {
                throw new RuntimeException("LLM API返回异常: 无message字段, response=" + response);
            }

            // 检查是否有工具调用
            JsonNode toolCallsNode = message.get("tool_calls");
            List<JsonNode> toolCalls = new ArrayList<>();
            if (toolCallsNode != null && !toolCallsNode.isNull()) {
                for (JsonNode tc : toolCallsNode) {
                    toolCalls.add(tc);
                }
            }

            if (toolCalls.isEmpty()) {
                // 最终文字回复，结束循环
                String content = message.has("content") ? message.get("content").asText() : "";
                AiMessage aiMsg = new AiMessage();
                aiMsg.setRole("assistant");
                aiMsg.setContent(content);
                aiMsg.setModelKey(modelKey);
                deltaMessages.add(aiMsg);
                break;
            }

            // 有工具调用 - 将assistant消息加入API历史
            Map<String, Object> assistantApiMsg = new LinkedHashMap<>();
            assistantApiMsg.put("role", "assistant");
            assistantApiMsg.put("content", message.has("content") && !message.get("content").isNull()
                    ? message.get("content").asText() : "");

            // 转换tool_calls为API格式
            List<Map<String, Object>> apiToolCalls = new ArrayList<>();
            for (JsonNode tc : toolCalls) {
                Map<String, Object> tcMap = new LinkedHashMap<>();
                tcMap.put("id", tc.get("id").asText());
                tcMap.put("type", "function");
                Map<String, Object> funcMap = new LinkedHashMap<>();
                funcMap.put("name", tc.get("function").get("name").asText());
                funcMap.put("arguments", tc.get("function").get("arguments").asText());
                tcMap.put("function", funcMap);
                apiToolCalls.add(tcMap);
            }
            assistantApiMsg.put("tool_calls", apiToolCalls);
            apiMessages.add(assistantApiMsg);

            // 将带tool_calls的assistant中间消息加入deltaMessages，保存到数据库
            AiMessage assistantToolCallMsg = new AiMessage();
            assistantToolCallMsg.setRole("assistant");
            assistantToolCallMsg.setContent(message.has("content") && !message.get("content").isNull()
                    ? message.get("content").asText() : "");
            assistantToolCallMsg.setModelKey(modelKey);
            try {
                assistantToolCallMsg.setToolCalls(MAPPER.writeValueAsString(apiToolCalls));
            } catch (Exception e) {
                assistantToolCallMsg.setToolCalls("[]");
            }
            deltaMessages.add(assistantToolCallMsg);

            // 执行每个工具调用
            for (JsonNode tc : toolCalls) {
                String toolCallId = tc.get("id").asText();
                String toolName = tc.get("function").get("name").asText();
                String argumentsStr = tc.get("function").get("arguments").asText();

                // 解析工具参数
                Map<String, Object> arguments;
                try {
                    arguments = MAPPER.readValue(argumentsStr, new TypeReference<>() {});
                } catch (Exception e) {
                    arguments = Collections.emptyMap();
                }

                // 调用MCP工具
                String toolResult;
                try {
                    toolResult = mcpManager.callTool(toolName, arguments);
                } catch (Exception e) {
                    toolResult = "工具执行失败: " + e.getMessage();
                    log.warn("MCP工具调用失败: {} - {}", toolName, e.getMessage());
                }

                // 将工具结果加入API历史
                Map<String, Object> toolApiMsg = new LinkedHashMap<>();
                toolApiMsg.put("role", "tool");
                toolApiMsg.put("tool_call_id", toolCallId);
                toolApiMsg.put("content", toolResult);
                apiMessages.add(toolApiMsg);

                // 记录工具调用消息到增量列表
                AiMessage toolMsg = new AiMessage();
                toolMsg.setRole("tool");
                toolMsg.setContent(toolResult);
                toolMsg.setToolName(toolName);
                toolMsg.setToolCallId(toolCallId);
                deltaMessages.add(toolMsg);
            }
        }

        return deltaMessages;
    }

    /**
     * 调用LLM API
     * 
     * 使用OkHttp发送POST请求到LLM API的/chat/completions端点。
     * 返回完整的JSON响应，由调用方解析。
     * 
     * @param baseUrl API基础URL
     * @param apiKey API密钥
     * @param payload 请求体
     * @return JSON响应
     */
    private JsonNode callLlmApi(String baseUrl, String apiKey, Map<String, Object> payload) {
        try {
            String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";
            String json = MAPPER.writeValueAsString(payload);

            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .post(RequestBody.create(json, MediaType.parse("application/json")))
                    .build();

            try (Response response = getHttpClient().newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    throw new RuntimeException("LLM API调用失败: HTTP " + response.code() + " " + errorBody);
                }
                String body = response.body() != null ? response.body().string() : "{}";
                return MAPPER.readTree(body);
            }
        } catch (IOException e) {
            throw new RuntimeException("LLM API调用异常: " + e.getMessage(), e);
        }
    }
}
