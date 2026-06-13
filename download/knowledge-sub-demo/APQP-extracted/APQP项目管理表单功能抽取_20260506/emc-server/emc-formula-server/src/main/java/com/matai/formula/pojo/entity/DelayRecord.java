package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * APQP延期记录实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_delay_record")
public class DelayRecord extends BaseEntity {

    /**
     * 业务类型（STAGE/FORM）
     */
    @TableField("biz_type")
    private String bizType;

    /**
     * 业务ID（按biz_type逻辑关联 apqp_project_stage.id 或 apqp_project_form.id）
     */
    @TableField("biz_id")
    private Long bizId;

    /**
     * 原计划完成日期
     */
    @TableField("plan_end_date")
    private LocalDate planEndDate;

    /**
     * 延期原因
     */
    @TableField("delay_reason")
    private String delayReason;

    /**
     * 审批状态（待审批/通过/驳回）
     */
    @TableField("approve_status")
    private String approveStatus;

    /**
     * 申请人ID（逻辑关联 sys_user.id）
     */
    @TableField("applicant_id")
    private Long applicantId;

    /**
     * 申请人姓名
     */
    @TableField("applicant_name")
    private String applicantName;

    /**
     * 审批人ID（逻辑关联 sys_user.id）
     */
    @TableField("approver_id")
    private Long approverId;

    /**
     * 审批人姓名
     */
    @TableField("approver_name")
    private String approverName;

    /**
     * 审批时间
     */
    @TableField("approve_time")
    private LocalDateTime approveTime;
}
