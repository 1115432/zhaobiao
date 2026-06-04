package com.ruoyi.system.domain.vo;

/**
 * 模板引用（生成副本）请求体
 */
public class TemplateReferenceRequest
{
    /** 引用关联的项目ID */
    private Long projectId;

    /** 副本名称 */
    private String copyName;

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getCopyName()
    {
        return copyName;
    }

    public void setCopyName(String copyName)
    {
        this.copyName = copyName;
    }
}
