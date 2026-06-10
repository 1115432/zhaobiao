package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import com.ruoyi.system.domain.dto.AiParseResultDto;
import com.ruoyi.system.component.AiChatStreamCallback;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

/**
 * 外部 AI 服务客户端接口
 * 封装文档理解、生成、检查三类 AI 调用，便于后续替换真实模型 endpoint
 */
public interface IAiExternalClient
{
    /**
     * 招标文件结构化解析
     *
     * @param fileName   文件名，用于生成上下文
     * @param fileUrl    文件地址
     * @param ragContext RAG 检索片段 JSON
     * @return 结构化解析结果
     */
    AiParseResultDto parseBidDocument(String fileName, String fileUrl, String ragContext);

    /**
     * 投标文件大纲规划
     *
     * @param parseResult  解析结果全量字段JSON
     * @param templateName 模板名称
     * @param ragContext   RAG检索上下文
     * @return 大纲JSON（含chapters数组，每项含title/keyPoints/keywords/estimatedWords）
     */
    JSONObject planOutline(String parseResult, String templateName, String ragContext);

    /**
     * 投标文件单章节内容生成
     *
     * @param chapterPlan  章节规划JSON（含title/keyPoints/keywords/estimatedWords）
     * @param parseResult  解析结果全量字段JSON
     * @param ragContext   该章节专属RAG上下文
     * @return 章节内容JSON（含title/content/format）
     */
    JSONObject generateChapter(String chapterPlan, String parseResult, String ragContext);

    /**
     * 投标文件偏离表生成
     *
     * @param parseResult     解析结果全量字段JSON
     * @param generatedContent 已生成的全部章节内容JSON
     * @return 偏离项JSON数组
     */
    JSONArray generateDeviations(String parseResult, String generatedContent);

    /**
     * 投标文件六维智能检查
     *
     * @param parseBaseline    解析基准 JSON
     * @param generatedContent 投标文件生成内容 JSON
     * @return 检查结果 JSON（含 dimensions/issues/coverage）
     */
    JSONObject checkBidDocument(String parseBaseline, String generatedContent);

    /**
     * 多模型流式对话（OpenAI 兼容）
     *
     * @param modelCode    模型编码 deepseek/glm/kimi
     * @param messages     多轮对话历史
     * @param systemPrompt 业务 System Prompt
     * @param callback     流式回调
     * @param cancelled    外部中止标记
     */
    void chatStream(String modelCode, List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled);
}
