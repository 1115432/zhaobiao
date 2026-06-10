package com.ruoyi.system.domain.vo;

/**
 * AI 助手消息中的知识库引用项
 */
public class AiChatRagRefVO
{
    /** 知识库名称 */
    private String kbName;

    /** 来源文件名 */
    private String sourceFile;

    /** 引用片段摘要 */
    private String snippet;

    public AiChatRagRefVO()
    {
    }

    public AiChatRagRefVO(String kbName, String sourceFile, String snippet)
    {
        this.kbName = kbName;
        this.sourceFile = sourceFile;
        this.snippet = snippet;
    }

    public String getKbName()
    {
        return kbName;
    }

    public void setKbName(String kbName)
    {
        this.kbName = kbName;
    }

    public String getSourceFile()
    {
        return sourceFile;
    }

    public void setSourceFile(String sourceFile)
    {
        this.sourceFile = sourceFile;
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
