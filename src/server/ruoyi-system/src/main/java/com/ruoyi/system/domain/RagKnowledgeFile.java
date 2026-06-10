package com.ruoyi.system.domain;

import java.util.Date;

/**
 * RAG知识库文件实体，对应 rag_knowledge_file
 */
public class RagKnowledgeFile
{
    private Long id;
    private Long kbId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String minioPath;
    private Integer parseStatus;
    private String parseError;
    private Integer vectorCount;
    private Integer vectorStatus;
    private String vectorError;
    private Integer chunks;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
    private String delFlag;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getKbId()
    {
        return kbId;
    }

    public void setKbId(Long kbId)
    {
        this.kbId = kbId;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getFileType()
    {
        return fileType;
    }

    public void setFileType(String fileType)
    {
        this.fileType = fileType;
    }

    public Long getFileSize()
    {
        return fileSize;
    }

    public void setFileSize(Long fileSize)
    {
        this.fileSize = fileSize;
    }

    public String getMinioPath()
    {
        return minioPath;
    }

    public void setMinioPath(String minioPath)
    {
        this.minioPath = minioPath;
    }

    public Integer getParseStatus()
    {
        return parseStatus;
    }

    public void setParseStatus(Integer parseStatus)
    {
        this.parseStatus = parseStatus;
    }

    public String getParseError()
    {
        return parseError;
    }

    public void setParseError(String parseError)
    {
        this.parseError = parseError;
    }

    public Integer getVectorCount()
    {
        return vectorCount;
    }

    public void setVectorCount(Integer vectorCount)
    {
        this.vectorCount = vectorCount;
    }

    public Integer getVectorStatus()
    {
        return vectorStatus;
    }

    public void setVectorStatus(Integer vectorStatus)
    {
        this.vectorStatus = vectorStatus;
    }

    public String getVectorError()
    {
        return vectorError;
    }

    public void setVectorError(String vectorError)
    {
        this.vectorError = vectorError;
    }

    public Integer getChunks()
    {
        return chunks;
    }

    public void setChunks(Integer chunks)
    {
        this.chunks = chunks;
    }

    public Long getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(Long createBy)
    {
        this.createBy = createBy;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Long getUpdateBy()
    {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy)
    {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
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
