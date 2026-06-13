package com.singulo.agentmanager.server.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 挂载/解除挂载请求体
 */
public class ProjectKbMountRequest {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long projectId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long kbId;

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
}
