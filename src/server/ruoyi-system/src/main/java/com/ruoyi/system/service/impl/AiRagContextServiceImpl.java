package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.system.domain.vo.SearchResultVO;
import com.ruoyi.system.service.IAiRagContextService;
import com.ruoyi.system.service.IRagKnowledgeService;

/**
 * RAG 上下文检索服务实现
 * 基于项目挂载 RAG 知识库的向量检索
 */
@Service
public class AiRagContextServiceImpl implements IAiRagContextService
{
    /** 单次检索最大返回条数 */
    private static final int SEARCH_LIMIT = 5;

    @Autowired
    private IRagKnowledgeService ragKnowledgeService;

    /**
     * 检索项目相关知识并组装 JSON 上下文
     */
    @Override
    public String searchAndBuildContext(Long projectId, String keywords)
    {
        List<String> snippets = searchSnippets(projectId, keywords);
        JSONObject ctx = new JSONObject();
        ctx.put("projectId", projectId != null ? String.valueOf(projectId) : null);
        ctx.put("keywords", keywords);
        ctx.put("snippetCount", snippets.size());
        ctx.put("snippets", snippets);
        return ctx.toJSONString();
    }

    /**
     * 从知识库检索相关片段文本
     */
    @Override
    public List<String> searchSnippets(Long projectId, String keywords)
    {
        List<String> result = new ArrayList<>();
        if (keywords == null || keywords.trim().isEmpty())
        {
            return result;
        }
        List<SearchResultVO> hits = ragKnowledgeService.searchByProjectMount(projectId, keywords.trim(), SEARCH_LIMIT);
        for (SearchResultVO hit : hits)
        {
            String text = hit.getSnippet() != null ? hit.getSnippet() : hit.getContent();
            if (text != null && !text.isEmpty())
            {
                String title = hit.getFileName() != null ? hit.getFileName() : "RAG";
                result.add(title + "：" + truncate(text, 500));
            }
        }
        return result;
    }

    /**
     * 截断过长文本，避免 AI 上下文溢出
     */
    private String truncate(String text, int maxLen)
    {
        if (text == null || text.length() <= maxLen)
        {
            return text;
        }
        return text.substring(0, maxLen) + "...";
    }
}
