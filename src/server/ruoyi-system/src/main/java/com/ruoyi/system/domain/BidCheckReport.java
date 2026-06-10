package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 合规检查报告表 bid_check_report
 * 存储投标文件智能检查结果
 * 包含检查状态、合规/不合规项数、检查明细、整改建议等
 *
 * @author system
 */
public class BidCheckReport
{
    /** 主键ID（雪花算法） */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 关联解析结果ID */
    private Long parseResultId;

    /** 被检查的生成任务ID */
    private Long generateTaskId;

    /** 投标文件URL */
    private String bidFileUrl;

    /** 检查状态（checking/compliant/non_compliant/partial） */
    private String checkStatus;

    /** 检查总项数 */
    private Integer totalItems;

    /** 合规项数 */
    private Integer compliantItems;

    /** 不合规项数 */
    private Integer nonCompliantItems;

    /** 部分合规项数 */
    private Integer partialItems;

    /** 综合评分0-100 */
    private Integer totalScore;

    /** 高危问题数 */
    private Integer highIssueCount;

    /** 中级警告数 */
    private Integer mediumIssueCount;

    /** 低级提示数 */
    private Integer lowIssueCount;

    /** 检查明细（JSON格式） */
    private String checkDetail;

    /** 整改建议 */
    private String suggestions;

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

    public Long getGenerateTaskId() { return generateTaskId; }
    public void setGenerateTaskId(Long generateTaskId) { this.generateTaskId = generateTaskId; }

    public String getBidFileUrl() { return bidFileUrl; }
    public void setBidFileUrl(String bidFileUrl) { this.bidFileUrl = bidFileUrl; }

    public String getCheckStatus() { return checkStatus; }
    public void setCheckStatus(String checkStatus) { this.checkStatus = checkStatus; }

    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }

    public Integer getCompliantItems() { return compliantItems; }
    public void setCompliantItems(Integer compliantItems) { this.compliantItems = compliantItems; }

    public Integer getNonCompliantItems() { return nonCompliantItems; }
    public void setNonCompliantItems(Integer nonCompliantItems) { this.nonCompliantItems = nonCompliantItems; }

    public Integer getPartialItems() { return partialItems; }
    public void setPartialItems(Integer partialItems) { this.partialItems = partialItems; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public Integer getHighIssueCount() { return highIssueCount; }
    public void setHighIssueCount(Integer highIssueCount) { this.highIssueCount = highIssueCount; }

    public Integer getMediumIssueCount() { return mediumIssueCount; }
    public void setMediumIssueCount(Integer mediumIssueCount) { this.mediumIssueCount = mediumIssueCount; }

    public Integer getLowIssueCount() { return lowIssueCount; }
    public void setLowIssueCount(Integer lowIssueCount) { this.lowIssueCount = lowIssueCount; }

    public String getCheckDetail() { return checkDetail; }
    public void setCheckDetail(String checkDetail) { this.checkDetail = checkDetail; }

    public String getSuggestions() { return suggestions; }
    public void setSuggestions(String suggestions) { this.suggestions = suggestions; }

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
        return "BidCheckReport{id=" + id
                + ", projectId=" + projectId
                + ", checkStatus='" + checkStatus + '\''
                + ", totalItems=" + totalItems
                + '}';
    }
}
