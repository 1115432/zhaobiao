package com.singulo.agentmanager.server.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * RAG知识库文件统一查询对象
 */
public class RagFileQuery {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long kbId;

    private String fileName;

    private Integer parseStatus;

    private Integer vectorStatus;

    private Integer page;
    private Integer size;

    public Long getKbId() {
        return kbId;
    }

    public void setKbId(Long kbId) {
        this.kbId = kbId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getParseStatus() {
        return parseStatus;
    }

    public void setParseStatus(Integer parseStatus) {
        this.parseStatus = parseStatus;
    }

    public Integer getVectorStatus() {
        return vectorStatus;
    }

    public void setVectorStatus(Integer vectorStatus) {
        this.vectorStatus = vectorStatus;
    }

    public Integer getPage() {
        return page == null ? 1 : page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size == null ? 10 : size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public int getOffset() {
        return (getPage() - 1) * getSize();
    }
}
