package com.singulo.agentmanager.server.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * MCP RAG 单条命中
 */
public class RagMcpSearchItem {

    private String fileId;

    /** 必须按 JSON 字符串输出，避免客户端用 IEEE754 解析数字导致 …600 变 …592 */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long kbId;

    private Double score;

    /** 命中 chunk 内容摘要，约 250-300 字，按 Unicode 字符边界截断 */
    private String snippet;

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public Long getKbId() {
        return kbId;
    }

    public void setKbId(Long kbId) {
        this.kbId = kbId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }
}
