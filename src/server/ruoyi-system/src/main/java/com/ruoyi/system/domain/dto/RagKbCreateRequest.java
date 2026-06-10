package com.ruoyi.system.domain.dto;

/**
 * RAG知识库创建/更新请求
 */
public class RagKbCreateRequest
{
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String iconColor;
    private String attr;
    private Long projectId;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getIcon()
    {
        return icon;
    }

    public void setIcon(String icon)
    {
        this.icon = icon;
    }

    public String getIconColor()
    {
        return iconColor;
    }

    public void setIconColor(String iconColor)
    {
        this.iconColor = iconColor;
    }

    public String getAttr()
    {
        return attr;
    }

    public void setAttr(String attr)
    {
        this.attr = attr;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }
}
