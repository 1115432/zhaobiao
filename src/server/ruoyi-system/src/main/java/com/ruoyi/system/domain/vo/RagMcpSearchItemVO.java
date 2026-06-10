package com.ruoyi.system.domain.vo;

/**
 * MCP RAG 单条命中
 */
public class RagMcpSearchItemVO
{
    private String fileId;
    private String kbId;
    private Double score;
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

    public Double getScore()
    {
        return score;
    }

    public void setScore(Double score)
    {
        this.score = score;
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
