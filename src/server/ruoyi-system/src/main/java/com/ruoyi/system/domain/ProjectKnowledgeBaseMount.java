package com.ruoyi.system.domain;

import java.util.Date;

/**
 * 项目知识库挂载关系实体，对应 project_knowledge_base_mount
 */
public class ProjectKnowledgeBaseMount
{
    private Long id;
    private Long projectId;
    private Long kbId;
    private Long mountUser;
    private Date mountTime;
    private String delFlag;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public Long getKbId()
    {
        return kbId;
    }

    public void setKbId(Long kbId)
    {
        this.kbId = kbId;
    }

    public Long getMountUser()
    {
        return mountUser;
    }

    public void setMountUser(Long mountUser)
    {
        this.mountUser = mountUser;
    }

    public Date getMountTime()
    {
        return mountTime;
    }

    public void setMountTime(Date mountTime)
    {
        this.mountTime = mountTime;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }
}
