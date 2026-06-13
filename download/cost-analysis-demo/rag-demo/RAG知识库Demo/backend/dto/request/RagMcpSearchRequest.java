package com.singulo.agentmanager.server.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * MCP 知识库向量检索请求（get_file_by_rag）
 */
public class RagMcpSearchRequest {

    /**
     * 查询字符串，支持空格/逗号/分号等分隔符，与 keywords 二选一或同时使用
     */
    private String query;

    /**
     * 关键词列表，至少 1 个（与 query 合并使用）
     */
    private List<String> keywords;

    /**
     * 可选，显式指定知识库 ID（字符串避免 Long 精度问题）
     */
    @JsonProperty("kb_ids")
    private List<String> kbIds;

    /**
     * 可选：通过项目ID自动查询挂载的知识库（优先级低于 kb_ids，高于 X-Project-Id 请求头）
     */
    @JsonProperty("project_id")
    private String projectId;

    /**
     * 可选：precise（默认）| broad，与对话侧 RAG 阈值/topK 对齐
     */
    private String mode;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getKbIds() {
        return kbIds;
    }

    public void setKbIds(List<String> kbIds) {
        this.kbIds = kbIds;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}
