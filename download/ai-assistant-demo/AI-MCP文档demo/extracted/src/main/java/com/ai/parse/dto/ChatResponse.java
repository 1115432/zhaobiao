package com.ai.parse.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 对话响应DTO
 * 返回AI对话的增量消息
 */
@Data
public class ChatResponse {

    /** API格式增量消息（含tool_call_id） */
    private List<Map<String, Object>> apiDelta;

    /** 展示用增量消息 */
    private List<Map<String, Object>> displayMessages;

    /** 是否完成 */
    private Boolean done;
}
