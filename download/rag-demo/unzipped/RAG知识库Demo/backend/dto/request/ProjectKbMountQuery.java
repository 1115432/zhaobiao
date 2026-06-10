package com.singulo.agentmanager.server.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 项目知识库挂载查询条件（DAO 层统一 Query 封装）
 */
public class ProjectKbMountQuery {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long projectId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long kbId;

    private int page = 1;
    private int size = 0;

    public ProjectKbMountQuery() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getKbId() {
        return kbId;
    }

    public void setKbId(Long kbId) {
        this.kbId = kbId;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getOffset() {
        return (page - 1) * size;
    }
}
