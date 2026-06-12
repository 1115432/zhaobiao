package com.ai.parse.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 对话请求DTO
 * 支持多轮对话，可携带文档上下文
 */
@Data
public class ChatRequest {

    /** 对话消息列表，每条消息包含role和content */
    private List<Map<String, String>> messages;

    /** 文档ID（可选），存在时注入文档内容作为上下文 */
    private Long docId;

    /** API Key（可选，默认使用配置中的key） */
    private String apiKey;

    /** 模型名称（可选，默认使用配置中的模型） */
    private String model;

    /** 温度参数（可选，默认0.7） */
    private Double temperature;

    /** 最大token数（可选，默认4096） */
    private Integer maxTokens;
}
