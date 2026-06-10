package com.ruoyi.system.service;

import java.util.List;

/**
 * RAG 上下文检索服务接口
 * 按项目检索知识库片段，为 AI 解析提供增强上下文
 */
public interface IAiRagContextService
{
    /**
     * 检索项目相关知识片段并组装为 JSON 上下文
     *
     * @param projectId 项目 ID
     * @param keywords  检索关键词
     * @return RAG 上下文 JSON 字符串
     */
    String searchAndBuildContext(Long projectId, String keywords);

    /**
     * 提取检索片段文本列表，供 AI 提示词拼接
     *
     * @param projectId 项目 ID
     * @param keywords  检索关键词
     * @return 片段文本列表
     */
    List<String> searchSnippets(Long projectId, String keywords);
}
