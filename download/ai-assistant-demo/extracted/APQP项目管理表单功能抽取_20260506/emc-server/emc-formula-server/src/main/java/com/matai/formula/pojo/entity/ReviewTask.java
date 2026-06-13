package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP评审任务实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_review_task")
public class ReviewTask extends BaseEntity {

    /**
     * 项目表单实例ID（逻辑关联 apqp_project_form.id）
     */
    @TableField("project_form_id")
    private Long projectFormId;

    /**
     * 修订版本
     */
    @TableField("revision")
    private Integer revision;

    /**
     * 评审状态（待评审/通过/驳回）
     */
    @TableField("status")
    private String status;

    /**
     * 评审人ID（逻辑关联 sys_user.id）
     */
    @TableField("reviewer_id")
    private Long reviewerId;

    /**
     * 评审人姓名
     */
    @TableField("reviewer_name")
    private String reviewerName;

    /**
     * 评审结论
     */
    @TableField("conclusion")
    private String conclusion;

    /**
     * 评审意见
     */
    @TableField("opinion")
    private String opinion;
}
