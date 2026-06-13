package com.ai.parse.service.impl;

import com.ai.parse.dto.AnalyzeResponse;
import com.ai.parse.service.AnalysisService;
import com.ai.parse.service.DeepSeekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI分析服务实现类
 * 构建文档分析专用System Prompt，调用DeepSeek AI进行结构化分析
 * 解析AI返回的JSON格式结果，提取摘要和关键信息
 */
@Service
public class AnalysisServiceImpl implements AnalysisService {

    @Autowired
    private DeepSeekService deepSeekService;

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 文档分析专用System Prompt模板
     * 指令AI扮演文档分析助手，输出结构化JSON结果
     * 包含角色定义、输出格式要求和文档内容注入占位符
     */
    private static final String SYSTEM_PROMPT_TEMPLATE =
            "你是一个专业的文档分析助手。请对以下文档内容进行深入分析，提取关键信息。\n\n" +
            "请按以下JSON格式输出分析结果（不要输出其他内容，只输出JSON）：\n" +
            "```json\n" +
            "{\n" +
            "  \"summary\": \"文档摘要（100-300字）\",\n" +
            "  \"key_info\": [\n" +
            "    {\"id\": 1, \"category\": \"信息类别\", \"value\": \"提取内容\", \"confidence\": \"高/中/低\", \"source\": \"来源章节名称（如：第三部分 七、15.3）\", \"page\": \"页码（如：P23）\"},\n" +
            "    {\"id\": 2, \"category\": \"信息类别\", \"value\": \"提取内容\", \"confidence\": \"高/中/低\", \"source\": \"来源章节名称\", \"page\": \"页码\"}\n" +
            "  ]\n" +
            "}\n" +
            "```\n\n" +
            "分析要求：\n" +
            "1. 摘要应概括文档的核心内容和目的\n" +
            "2. 关键信息应提取文档中最重要的数据点，如项目名称、金额、日期、负责人等\n" +
            "3. 每条信息的置信度根据其在文档中的明确程度判断\n" +
            "4. 至少提取5条关键信息\n" +
            "5. 【溯源要求-必须填写】每条关键信息必须标注来源章节（source字段）和页码（page字段），格式为 P+数字（如P23），原文未注明页码则填写所在章节名称\n\n" +
            "文档内容如下：\n---\n%s\n---";

    /**
     * 分析文档内容
     * 1. 构建文档分析专用System Prompt
     * 2. 调用DeepSeek AI获取分析结果
     * 3. 解析AI返回的结构化JSON
     * @param docId 文档ID
     * @param content 文档全文内容
     * @return 分析响应（包含摘要和关键信息列表）
     */
    @Override
    public AnalyzeResponse analyzeDocument(Long docId, String content) {
        /* 构建System Prompt，注入文档全文内容 */
        String systemPrompt = String.format(SYSTEM_PROMPT_TEMPLATE, content);

        /* 构建消息列表 */
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", "请分析以上文档内容，提取关键信息。");
        messages.add(userMsg);

        /* 调用DeepSeek AI */
        String aiResponse = deepSeekService.chat(messages, null, null, null, null);

        /* 解析AI返回的结构化JSON */
        return parseAnalysisResult(aiResponse);
    }

    /**
     * 解析AI返回的分析结果JSON
     * 尝试从AI回复中提取JSON内容，解析为AnalyzeResponse
     * 支持AI在JSON前后添加额外文本的情况
     * @param aiResponse AI回复内容
     * @return 分析响应
     */
    private AnalyzeResponse parseAnalysisResult(String aiResponse) {
        try {
            /* 尝试直接解析 */
            return parseJson(aiResponse);
        } catch (Exception e1) {
            /* 尝试从代码块中提取JSON */
            try {
                String json = extractJsonFromCodeBlock(aiResponse);
                return parseJson(json);
            } catch (Exception e2) {
                /* 解析失败，返回原始文本作为摘要 */
                AnalyzeResponse response = new AnalyzeResponse();
                response.setSummary(aiResponse);
                response.setKeyInfo(new ArrayList<>());
                return response;
            }
        }
    }

    /**
     * 从Markdown代码块中提取JSON内容
     * 支持```json...```和```...```格式
     * @param text 包含代码块的文本
     * @return 提取的JSON字符串
     */
    private String extractJsonFromCodeBlock(String text) {
        /* 尝试匹配```json...``` */
        int start = text.indexOf("```json");
        if (start >= 0) {
            int end = text.indexOf("```", start + 7);
            if (end > start) {
                return text.substring(start + 7, end).trim();
            }
        }
        /* 尝试匹配```...``` */
        start = text.indexOf("```");
        if (start >= 0) {
            int end = text.indexOf("```", start + 3);
            if (end > start) {
                String content = text.substring(start + 3, end).trim();
                /* 跳过可能的语言标识行 */
                if (content.startsWith("json\n")) {
                    content = content.substring(5);
                }
                return content;
            }
        }
        /* 尝试找JSON对象 */
        int objStart = text.indexOf("{");
        int objEnd = text.lastIndexOf("}");
        if (objStart >= 0 && objEnd > objStart) {
            return text.substring(objStart, objEnd + 1);
        }
        throw new RuntimeException("无法从AI回复中提取JSON");
    }

    /**
     * 将JSON字符串解析为AnalyzeResponse对象
     * @param json JSON字符串
     * @return 分析响应
     */
    private AnalyzeResponse parseJson(String json) throws Exception {
        JsonNode root = objectMapper.readTree(json);
        AnalyzeResponse response = new AnalyzeResponse();

        /* 解析摘要 */
        if (root.has("summary")) {
            response.setSummary(root.get("summary").asText());
        }

        /* 解析关键信息列表 */
        List<AnalyzeResponse.KeyInfo> keyInfoList = new ArrayList<>();
        if (root.has("key_info") && root.get("key_info").isArray()) {
            for (JsonNode node : root.get("key_info")) {
                AnalyzeResponse.KeyInfo info = new AnalyzeResponse.KeyInfo();
                if (node.has("id")) info.setId(node.get("id").asInt());
                if (node.has("category")) info.setCategory(node.get("category").asText());
                if (node.has("value")) info.setValue(node.get("value").asText());
                if (node.has("confidence")) info.setConfidence(node.get("confidence").asText());
                if (node.has("source")) info.setSource(node.get("source").asText());
                if (node.has("page")) info.setPage(node.get("page").asText());
                keyInfoList.add(info);
            }
        }
        response.setKeyInfo(keyInfoList);
        return response;
    }
}
