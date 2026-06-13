package com.ai.parse.service;

import com.ai.parse.dto.AnalyzeResponse;

/**
 * AI分析服务接口
 * 提供文档内容AI分析功能
 */
public interface AnalysisService {

    /**
     * 分析文档内容
     * 构建文档分析专用System Prompt，调用DeepSeek AI获取结构化分析结果
     * @param docId 文档ID
     * @param content 文档全文内容
     * @return 分析响应（包含摘要和关键信息列表）
     */
    AnalyzeResponse analyzeDocument(Long docId, String content);
}
