package com.ai.parse.service;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

/**
 * DeepSeek AI服务接口
 * 提供与DeepSeek API交互的能力
 */
public interface DeepSeekService {

    /**
     * 调用DeepSeek对话接口
     * 发送消息列表，获取AI回复
     * @param messages 消息列表，每条消息包含role和content
     * @param apiKey API密钥（可选，为null则使用默认配置）
     * @param model 模型名称（可选，为null则使用默认配置）
     * @param temperature 温度参数（可选，为null则使用默认配置）
     * @param maxTokens 最大token数（可选，为null则使用默认配置）
     * @return AI回复内容
     */
    String chat(List<Map<String, String>> messages, String apiKey, String model,
                Double temperature, Integer maxTokens);

    /**
     * 调用DeepSeek对话接口（流式，返回完整响应JSON）
     * 用于需要获取完整API响应的场景
     * @param messages 消息列表
     * @param apiKey API密钥
     * @param model 模型名称
     * @param temperature 温度参数
     * @param maxTokens 最大token数
     * @return 完整的API响应JSON字符串
     */
    String chatRaw(List<Map<String, String>> messages, String apiKey, String model,
                   Double temperature, Integer maxTokens);

    /**
     * 调用DeepSeek对话接口（支持Function Calling工具调用）
     * 发送 messages + tools，AI可能返回普通content或tool_calls
     * 等价于 chatWithTools(messages, tools, "auto")
     * @param messages 消息列表（含role, content, tool_calls, tool_call_id等字段）
     * @param tools   工具定义列表（OpenAI格式：[{type:"function", function:{name,description,parameters}}]）
     * @return 完整的 assistant message 节点（包含 content 和可能的 tool_calls 数组）
     */
    JsonNode chatWithTools(List<Map<String, Object>> messages, List<Map<String, Object>> tools);

    /**
     * 调用DeepSeek对话接口（支持Function Calling，并允许显式指定 tool_choice）
     * 用于强制 AI 调用特定工具或必须调用某个工具
     * @param messages   消息列表
     * @param tools      工具定义列表
     * @param toolChoice 取值：
     *                   - "auto"：模型自由决定是否调用工具
     *                   - "none"：禁止调用工具
     *                   - "required"：必须至少调用一个工具
     *                   - Map形如 {"type":"function","function":{"name":"xxx"}}：强制调用具体工具
     *                   传 null 视为 "auto"
     * @return 完整的 assistant message 节点
     */
    JsonNode chatWithTools(List<Map<String, Object>> messages, List<Map<String, Object>> tools, Object toolChoice);
}
