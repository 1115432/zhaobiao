package com.ai.parse.controller;

import com.ai.parse.dto.ApiResponse;
import com.ai.parse.dto.ChatRequest;
import com.ai.parse.dto.ChatResponse;
import com.ai.parse.service.DeepSeekService;
import com.ai.parse.service.DocParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对话控制器
 * 处理多轮对话请求，支持文档上下文注入
 * 参考demo/app.py中的chat函数逻辑
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private DocParserService docParserService;

    /**
     * 多轮对话接口
     * 接收消息列表，可选注入文档上下文，调用DeepSeek AI获取回复
     * @param request 对话请求（包含messages、docId、apiKey、model等）
     * @return 对话响应（包含apiDelta、displayMessages、done）
     */
    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(@RequestBody ChatRequest request) {
        /* 校验消息列表 */
        if (request.getMessages() == null || request.getMessages().isEmpty()) {
            return ApiResponse.error(400, "消息列表不能为空");
        }

        /* 构建消息列表，可选注入文档上下文 */
        List<Map<String, String>> messages = new ArrayList<>(request.getMessages());

        /* 若docId存在，查询文档内容，构建上下文System Prompt插入messages头部 */
        if (request.getDocId() != null) {
            try {
                String docContent = docParserService.getDocContent(request.getDocId());
                Map<String, String> contextMsg = new HashMap<>();
                contextMsg.put("role", "system");
                contextMsg.put("content", "以下是用户上传的文档内容，请基于此内容回答问题：\n\n" + docContent);
                messages.add(0, contextMsg);
            } catch (Exception e) {
                /* 文档查询失败时不阻塞对话，仅记录日志 */
                // 日志记录可后续补充
            }
        }

        /* 调用DeepSeek AI对话 */
        String aiReply = deepSeekService.chat(
                messages,
                request.getApiKey(),
                request.getModel(),
                request.getTemperature(),
                request.getMaxTokens()
        );

        /* 构建响应 */
        ChatResponse response = new ChatResponse();

        /* API增量消息 */
        List<Map<String, Object>> apiDelta = new ArrayList<>();
        Map<String, Object> apiMsg = new HashMap<>();
        apiMsg.put("role", "assistant");
        apiMsg.put("content", aiReply);
        apiDelta.add(apiMsg);
        response.setApiDelta(apiDelta);

        /* 展示用增量消息 */
        List<Map<String, Object>> displayMessages = new ArrayList<>();
        Map<String, Object> displayMsg = new HashMap<>();
        displayMsg.put("role", "assistant");
        displayMsg.put("content", aiReply);
        displayMessages.add(displayMsg);
        response.setDisplayMessages(displayMessages);

        response.setDone(true);

        return ApiResponse.success(response);
    }
}
