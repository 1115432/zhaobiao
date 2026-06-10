package com.ruoyi.system.domain.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * MCP 知识库向量检索请求
 */
public class RagMcpSearchRequest
{
    private String query;
    private List<String> keywords;

    @JsonProperty("kb_ids")
    private List<String> kbIds;

    @JsonProperty("project_id")
    private String projectId;

    private String mode;

    public String getQuery()
    {
        return query;
    }

    public void setQuery(String query)
    {
        this.query = query;
    }

    public List<String> getKeywords()
    {
        return keywords;
    }

    public void setKeywords(List<String> keywords)
    {
        this.keywords = keywords;
    }

    public List<String> getKbIds()
    {
        return kbIds;
    }

    public void setKbIds(List<String> kbIds)
    {
        this.kbIds = kbIds;
    }

    public String getProjectId()
    {
        return projectId;
    }

    public void setProjectId(String projectId)
    {
        this.projectId = projectId;
    }

    public String getMode()
    {
        return mode;
    }

    public void setMode(String mode)
    {
        this.mode = mode;
    }
}
