package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 风险预警表 bid_risk_alert
 * 存储AI从招标文件中提取的风险预警信息
 * 包含风险类型、等级、描述、应对建议、处理状态等
 *
 * @author system
 */
public class BidRiskAlert
{
    /** 主键ID（雪花算法） */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 关联解析结果ID（解析阶段风险归属） */
    private Long parseResultId;

    /** 风险类型（qualification/price/schedule/legal） */
    private String riskType;

    /** 风险等级（high/medium/low） */
    private String riskLevel;

    /** 风险标题 */
    private String riskTitle;

    /** 风险描述 */
    private String riskDescription;

    /** 应对建议 */
    private String suggestion;

    /** 处理状态（pending/processing/resolved/ignored） */
    private String status;

    /** 处理人ID */
    private Long handlerId;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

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

    public String getRiskType() { return riskType; }
    public void setRiskType(String riskType) { this.riskType = riskType; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getRiskTitle() { return riskTitle; }
    public void setRiskTitle(String riskTitle) { this.riskTitle = riskTitle; }

    public String getRiskDescription() { return riskDescription; }
    public void setRiskDescription(String riskDescription) { this.riskDescription = riskDescription; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }

    public Date getHandleTime() { return handleTime; }
    public void setHandleTime(Date handleTime) { this.handleTime = handleTime; }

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
        return "BidRiskAlert{id=" + id
                + ", projectId=" + projectId
                + ", riskType='" + riskType + '\''
                + ", riskLevel='" + riskLevel + '\''
                + ", riskTitle='" + riskTitle + '\''
                + '}';
    }
}
