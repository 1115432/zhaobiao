package com.ruoyi.system.domain;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 审批流程模板表 bid_approval_flow_template
 * 定义审批流程模板，一个模板包含多个审批节点（bid_approval_node_template）
 * 发起审批时选择模板，按模板节点顺序逐级审批
 *
 * @author system
 */
public class BidApprovalFlowTemplate
{
    /** 主键ID */
    private Long id;

    /** 模板名称 */
    private String templateName;

    /** 模板编码（唯一） */
    private String templateCode;

    /** 模板说明 */
    private String description;

    /** 状态：0启用 1停用 */
    private Integer status;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 节点模板列表（关联查询，非表字段） */
    private List<BidApprovalNodeTemplate> nodes;

    // ============================================================
    // Getter / Setter
    // ============================================================

    /** 获取主键ID */
    public Long getId()
    {
        return id;
    }

    /** 设置主键ID */
    public void setId(Long id)
    {
        this.id = id;
    }

    /** 获取模板名称 */
    public String getTemplateName()
    {
        return templateName;
    }

    /** 设置模板名称 */
    public void setTemplateName(String templateName)
    {
        this.templateName = templateName;
    }

    /** 获取模板编码 */
    public String getTemplateCode()
    {
        return templateCode;
    }

    /** 设置模板编码 */
    public void setTemplateCode(String templateCode)
    {
        this.templateCode = templateCode;
    }

    /** 获取模板说明 */
    public String getDescription()
    {
        return description;
    }

    /** 设置模板说明 */
    public void setDescription(String description)
    {
        this.description = description;
    }

    /** 获取模板状态 */
    public Integer getStatus()
    {
        return status;
    }

    /** 设置模板状态 */
    public void setStatus(Integer status)
    {
        this.status = status;
    }

    /** 获取创建人 */
    public String getCreateBy()
    {
        return createBy;
    }

    /** 设置创建人 */
    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    /** 获取创建时间 */
    public Date getCreateTime()
    {
        return createTime;
    }

    /** 设置创建时间 */
    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    /** 获取更新人 */
    public String getUpdateBy()
    {
        return updateBy;
    }

    /** 设置更新人 */
    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    /** 获取更新时间 */
    public Date getUpdateTime()
    {
        return updateTime;
    }

    /** 设置更新时间 */
    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    /** 获取节点模板列表 */
    public List<BidApprovalNodeTemplate> getNodes()
    {
        return nodes;
    }

    /** 设置节点模板列表 */
    public void setNodes(List<BidApprovalNodeTemplate> nodes)
    {
        this.nodes = nodes;
    }

    @Override
    public String toString()
    {
        return "BidApprovalFlowTemplate{id=" + id
                + ", templateName='" + templateName + '\''
                + ", templateCode='" + templateCode + '\''
                + ", status=" + status + '}';
    }
}
