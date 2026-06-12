package com.ai.chat.service;

import com.ai.chat.entity.AiMessage;
import com.ai.chat.mcp.McpManager;

import java.util.List;
import java.util.Map;

/**
 * LLM大语言模型服务接口
 * 
 * 封装对DeepSeek、GLM、Kimi三个大语言模型的调用逻辑。
 * 三个模型均使用OpenAI兼容API格式，通过不同的base_url和api_key区分。
 * 支持流式输出（SSE）和MCP工具调用循环处理。
 */
public interface LlmService {

    /**
     * 发送消息到LLM并获取回复（含MCP工具调用循环）
     * 
     * 核心对话方法，实现以下流程：
     * 1. 组装LLM请求（上下文+规则+技能+MCP工具定义）
     * 2. 调用LLM模型
     * 3. 若LLM返回tool_calls，执行MCP工具并回传结果，循环直至获取最终文字回复
     * 4. 返回完整的消息增量列表（含工具调用中间结果）
     * 
     * @param modelKey 模型标识(deepseek/glm/kimi)
     * @param messages 对话上下文消息列表
     * @param systemPrompt 系统提示词（规则+技能拼接）
     * @param toolDefs MCP工具定义列表
     * @param mcpManager MCP管理器（用于执行工具调用）
     * @return 消息增量列表（包含assistant/tool/assistant等中间结果）
     */
    List<AiMessage> chatWithToolLoop(String modelKey, List<AiMessage> messages,
                                      String systemPrompt, List<Map<String, Object>> toolDefs,
                                      McpManager mcpManager);
}
