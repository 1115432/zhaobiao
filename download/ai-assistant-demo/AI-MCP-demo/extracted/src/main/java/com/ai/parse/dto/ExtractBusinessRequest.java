package com.ai.parse.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 业务信息提取请求DTO
 * 发送对话消息列表，由LLM分析后提取投标业务信息
 */
@Data
public class ExtractBusinessRequest {

    /** 文档ID */
    private Long docId;

    /** 对话消息列表，每条消息包含role和content */
    private List<Map<String, String>> messages;
}
