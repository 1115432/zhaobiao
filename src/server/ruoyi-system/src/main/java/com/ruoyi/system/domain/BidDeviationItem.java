package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 偏离表项 bid_deviation_item
 * 存储投标文件与招标文件要求的偏离对比信息
 * 包含招标要求、投标响应、偏离类型等
 *
 * @author system
 */
public class BidDeviationItem
{
    /** 主键ID（雪花算法） */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 关联解析结果ID */
    private Long parseResultId;

    /** 招标要求条款 */
    private String requirement;

    /** 投标响应内容 */
    private String response;

    /** 偏离类型（完全响应/正偏离/负偏离/未响应） */
    private String deviationType;

    /** 来源章节 */
    private String sourceChapter;

    /** 备注 */
    private String remark;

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

    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public String getDeviationType() { return deviationType; }
    public void setDeviationType(String deviationType) { this.deviationType = deviationType; }

    public String getSourceChapter() { return sourceChapter; }
    public void setSourceChapter(String sourceChapter) { this.sourceChapter = sourceChapter; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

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
        return "BidDeviationItem{id=" + id
                + ", projectId=" + projectId
                + ", deviationType='" + deviationType + '\''
                + '}';
    }
}
