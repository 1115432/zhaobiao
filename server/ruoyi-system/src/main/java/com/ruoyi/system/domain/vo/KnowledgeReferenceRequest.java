package com.ruoyi.system.domain.vo;

/**
 * 知识条目引用请求体
 * 用于 /knowledge/items/{id}/reference 接口封装引用场景、项目ID等参数
 */
public class KnowledgeReferenceRequest
{
    /** 引用所在项目ID */
    private Long projectId;

    /** 引用发生的业务场景描述 */
    private String referenceScene;

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public String getReferenceScene()
    {
        return referenceScene;
    }

    public void setReferenceScene(String referenceScene)
    {
        this.referenceScene = referenceScene;
    }
}
