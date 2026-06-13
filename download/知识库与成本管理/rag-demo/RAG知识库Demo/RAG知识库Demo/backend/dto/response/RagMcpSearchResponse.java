package com.singulo.agentmanager.server.dto.response;

import java.util.List;

/**
 * MCP 知识库向量检索结果
 */
public class RagMcpSearchResponse {

    private List<String> fileIds;

    private List<RagMcpSearchItem> items;

    /**
     * Milvus 部分失败等降级提示，可选
     */
    private String warning;

    public List<String> getFileIds() {
        return fileIds;
    }

    public void setFileIds(List<String> fileIds) {
        this.fileIds = fileIds;
    }

    public List<RagMcpSearchItem> getItems() {
        return items;
    }

    public void setItems(List<RagMcpSearchItem> items) {
        this.items = items;
    }

    public String getWarning() {
        return warning;
    }

    public void setWarning(String warning) {
        this.warning = warning;
    }
}
