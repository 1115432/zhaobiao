package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * 标书解析结果表 bid_parse_result
 * 存储AI对招标文件解析后提取的关键信息
 * 包含项目概况、资质要求、评分标准、技术参数、商务条款、工期要求等
 *
 * @author system
 */
public class BidParseResult
{
    /** 主键ID（雪花算法） */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 关联项目ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long projectId;

    /** 原始文件URL */
    private String fileUrl;

    /** 原始文件名 */
    private String fileName;

    /** 解析状态（parsing/parsed/failed） */
    private String parseStatus;

    /** 项目概况（AI提取） */
    private String projectSummary;

    /** 资质要求（AI提取，JSON格式） */
    private String qualificationReq;

    /** 评分标准（AI提取，JSON格式） */
    private String scoringCriteria;

    /** 技术参数（AI提取，JSON格式） */
    private String technicalParams;

    /** 商务条款（AI提取，JSON格式） */
    private String commercialTerms;

    /** 工期要求（AI提取，JSON格式） */
    private String scheduleReq;

    /** AI原始响应 */
    private String rawAiResponse;

    /** 参标决策（pending/bid/abandon） */
    private String bidDecision;

    /** 放弃参标原因 */
    private String abandonReason;

    /** RAG检索上下文JSON */
    private String ragContext;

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

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getParseStatus() { return parseStatus; }
    public void setParseStatus(String parseStatus) { this.parseStatus = parseStatus; }

    public String getProjectSummary() { return projectSummary; }
    public void setProjectSummary(String projectSummary) { this.projectSummary = projectSummary; }

    public String getQualificationReq() { return qualificationReq; }
    public void setQualificationReq(String qualificationReq) { this.qualificationReq = qualificationReq; }

    public String getScoringCriteria() { return scoringCriteria; }
    public void setScoringCriteria(String scoringCriteria) { this.scoringCriteria = scoringCriteria; }

    public String getTechnicalParams() { return technicalParams; }
    public void setTechnicalParams(String technicalParams) { this.technicalParams = technicalParams; }

    public String getCommercialTerms() { return commercialTerms; }
    public void setCommercialTerms(String commercialTerms) { this.commercialTerms = commercialTerms; }

    public String getScheduleReq() { return scheduleReq; }
    public void setScheduleReq(String scheduleReq) { this.scheduleReq = scheduleReq; }

    public String getRawAiResponse() { return rawAiResponse; }
    public void setRawAiResponse(String rawAiResponse) { this.rawAiResponse = rawAiResponse; }

    public String getBidDecision() { return bidDecision; }
    public void setBidDecision(String bidDecision) { this.bidDecision = bidDecision; }

    public String getAbandonReason() { return abandonReason; }
    public void setAbandonReason(String abandonReason) { this.abandonReason = abandonReason; }

    public String getRagContext() { return ragContext; }
    public void setRagContext(String ragContext) { this.ragContext = ragContext; }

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
        return "BidParseResult{id=" + id
                + ", projectId=" + projectId
                + ", fileName='" + fileName + '\''
                + ", parseStatus='" + parseStatus + '\''
                + '}';
    }
}
