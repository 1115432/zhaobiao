package com.ruoyi.system.domain.vo;

/**
 * 向量检索结果项
 */
public class SearchResultVO
{
    private String fileId;
    private String kbId;
    private String fileName;
    private Double score;
    private String content;
    private String snippet;

    public String getFileId()
    {
        return fileId;
    }

    public void setFileId(String fileId)
    {
        this.fileId = fileId;
    }

    public String getKbId()
    {
        return kbId;
    }

    public void setKbId(String kbId)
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

    public Double getScore()
    {
        return score;
    }

    public void setScore(Double score)
    {
        this.score = score;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getSnippet()
    {
        return snippet;
    }

    public void setSnippet(String snippet)
    {
        this.snippet = snippet;
    }
}
