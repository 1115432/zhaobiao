package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 文件生成任务表 bid_generate_task
 * 存储投标文件AI生成任务信息
 * 包含生成状态、生成内容、审核状态、审核意见等
 *
 * @author system
 */
public class BidGenerateTask
{
    /** 主键ID（雪花算法） */
    private Long id;

    /** 关联项目ID */
    private Long projectId;

    /** 关联解析结果ID */
    private Long parseResultId;

    /** 文件类型（technical/business/qualification） */
    private String docType;

    /** 引用模板ID */
    private Long templateId;

    /** 生成状态（draft/generating/completed/failed） */
    private String generateStatus;

    /** 生成内容 */
    private String generatedContent;

    /** 定稿文件URL */
    private String fileUrl;

    /** 生成版本号 */
    private Integer versionNo;

    /** 审核状态（pending/approved/rejected） */
    private String reviewStatus;

    /** 审核人ID */
    private Long reviewerId;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reviewTime;

    /** 审核意见 */
    private String reviewComment;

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

    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }

    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }

    public String getGenerateStatus() { return generateStatus; }
    public void setGenerateStatus(String generateStatus) { this.generateStatus = generateStatus; }

    public String getGeneratedContent() { return generatedContent; }
    public void setGeneratedContent(String generatedContent) { this.generatedContent = generatedContent; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }

    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public Date getReviewTime() { return reviewTime; }
    public void setReviewTime(Date reviewTime) { this.reviewTime = reviewTime; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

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
        return "BidGenerateTask{id=" + id
                + ", projectId=" + projectId
                + ", docType='" + docType + '\''
                + ", generateStatus='" + generateStatus + '\''
                + '}';
    }
}
