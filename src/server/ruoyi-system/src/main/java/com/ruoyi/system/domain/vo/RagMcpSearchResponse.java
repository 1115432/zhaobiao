package com.ruoyi.system.domain.vo;

import java.util.List;

/**
 * MCP 知识库向量检索响应
 */
public class RagMcpSearchResponse
{
    private List<String> fileIds;
    private List<RagMcpSearchItemVO> items;
    private String warning;

    public List<String> getFileIds()
    {
        return fileIds;
    }

    public void setFileIds(List<String> fileIds)
    {
        this.fileIds = fileIds;
    }

    public List<RagMcpSearchItemVO> getItems()
    {
        return items;
    }

    public void setItems(List<RagMcpSearchItemVO> items)
    {
        this.items = items;
    }

    public String getWarning()
    {
        return warning;
    }

    public void setWarning(String warning)
    {
        this.warning = warning;
    }
}
