package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 合规审查项 bid_compliance_item
 * 存储合规性审查的逐项检查结果
 * 包含审查类别、审查项名称、合规状态、详情、整改建议等
 *
 * @author system
 */
public class BidComplianceItem
{
    /** 主键ID（雪花算法） */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 关联解析结果ID（解析阶段合规项） */
    private Long parseResultId;

    /** 关联检查报告ID */
    private Long checkReportId;

    /** 审查类别（资质合规/文件规范/工期合规/人员合规/报价合规） */
    private String category;

    /** 审查项名称 */
    private String itemName;

    /** 合规状态（pass/fail/warn/pending） */
    private String status;

    /** 审查详情描述 */
    private String detail;

    /** 整改建议 */
    private String suggestion;

    /** 是否有效 */
    private Integer isValid;

    /** 创建人 */
    private Long createUser;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新人 */
    private Long updateUser;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 租户ID */
    private Long tenantId;

    // ============================================================
    // Getter / Setter
    // ============================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getParseResultId() { return parseResultId; }
    public void setParseResultId(Long parseResultId) { this.parseResultId = parseResultId; }

    public Long getCheckReportId() { return checkReportId; }
    public void setCheckReportId(Long checkReportId) { this.checkReportId = checkReportId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public Integer getIsValid() { return isValid; }
    public void setIsValid(Integer isValid) { this.isValid = isValid; }

    public Long getCreateUser() { return createUser; }
    public void setCreateUser(Long createUser) { this.createUser = createUser; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Long getUpdateUser() { return updateUser; }
    public void setUpdateUser(Long updateUser) { this.updateUser = updateUser; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    @Override
    public String toString()
    {
        return "BidComplianceItem{id=" + id
                + ", projectId=" + projectId
                + ", category='" + category + '\''
                + ", itemName='" + itemName + '\''
                + ", status='" + status + '\''
                + '}';
    }
}
