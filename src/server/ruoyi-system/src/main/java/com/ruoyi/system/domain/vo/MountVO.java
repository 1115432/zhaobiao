package com.ruoyi.system.domain.vo;

import java.util.Date;

/**
 * 项目挂载知识库视图
 */
public class MountVO
{
    private String mountId;
    private String kbId;
    private String kbName;
    private String kbAttr;
    private String icon;
    private String iconColor;
    private Integer fileCount;
    private Integer vectorCount;
    private Date mountTime;

    public String getMountId()
    {
        return mountId;
    }

    public void setMountId(String mountId)
    {
        this.mountId = mountId;
    }

    public String getKbId()
    {
        return kbId;
    }

    public void setKbId(String kbId)
    {
        this.kbId = kbId;
    }

    public String getKbName()
    {
        return kbName;
    }

    public void setKbName(String kbName)
    {
        this.kbName = kbName;
    }

    public String getKbAttr()
    {
        return kbAttr;
    }

    public void setKbAttr(String kbAttr)
    {
        this.kbAttr = kbAttr;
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

    public Integer getFileCount()
    {
        return fileCount;
    }

    public void setFileCount(Integer fileCount)
    {
        this.fileCount = fileCount;
    }

    public Integer getVectorCount()
    {
        return vectorCount;
    }

    public void setVectorCount(Integer vectorCount)
    {
        this.vectorCount = vectorCount;
    }

    public Date getMountTime()
    {
        return mountTime;
    }

    public void setMountTime(Date mountTime)
    {
        this.mountTime = mountTime;
    }
}
