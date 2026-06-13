package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告审核记录实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_audit")
public class ReportAudit extends BaseEntity {

    /**
     * 关联报告实例ID
     */
    @TableField("report_instance_id")
    private Long reportInstanceId;

    /**
     * 审核结果：1-通过 2-驳回
     */
    @TableField("audit_result")
    private Integer auditResult;

    /**
     * 质量复核（附加电子签章并归档）：0-否 1-是
     */
    @TableField("quality_check")
    private Integer qualityCheck;

    /**
     * 驳回原因（驳回时必填）
     */
    @TableField("reject_reason")
    private String rejectReason;

    /**
     * 审核人ID
     */
    @TableField("audit_user")
    private Long auditUser;

    /**
     * 审核人姓名
     */
    @TableField("audit_user_name")
    private String auditUserName;

    /**
     * 审核时间
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;
}
