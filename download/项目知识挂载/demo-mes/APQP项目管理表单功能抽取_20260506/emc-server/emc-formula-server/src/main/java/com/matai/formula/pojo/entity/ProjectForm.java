package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * APQP项目表单实例实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_form")
public class ProjectForm extends BaseEntity {

    /**
     * 项目ID（逻辑关联 apqp_project.id）
     */
    @TableField("project_id")
    private Long projectId;

    /**
     * 项目阶段实例ID（逻辑关联 apqp_project_stage.id）
     */
    @TableField("project_stage_id")
    private Long projectStageId;

    /**
     * 表单模板ID（逻辑关联 apqp_form_tpl.id）
     */
    @TableField("form_tpl_id")
    private Long formTplId;

    /**
     * 表单名称快照
     */
    @TableField("form_name")
    private String formName;

    /**
     * 文件编号快照
     */
    @TableField("file_code")
    private String fileCode;

    /**
     * 页面标识快照
     */
    @TableField("page_key")
    private String pageKey;
    
    /**
     * 表单内容（JSON格式）
     */
    @TableField("form_content")
    private String formContent;

    /**
     * 表单状态（草稿/待评审/已通过/已驳回/已归档）
     */
    @TableField("status")
    private String status;

    /**
     * 修订版本（从1开始）
     */
    @TableField("revision")
    private Integer revision;

    /**
     * 展示编号/受控编号
     */
    @TableField("doc_number")
    private String docNumber;

    /**
     * 表单责任人ID（逻辑关联 sys_user.id）
     */
    @TableField("owner_id")
    private Long ownerId;

    /**
     * 表单责任人姓名
     */
    @TableField("owner_name")
    private String ownerName;

    /**
     * 提交时间
     */
    @TableField("submit_time")
    private LocalDateTime submitTime;

    /**
     * 归档时间
     */
    @TableField("archived_time")
    private LocalDateTime archivedTime;

    /**
     * 内容序号（阶段内排序）
     */
    @TableField("content_order")
    private Integer contentOrder;

    /**
     * 责任部门ID
     */
    @TableField("department_id")
    private Long departmentId;

    /**
     * 责任部门名称
     */
    @TableField("department_name")
    private String departmentName;

    /**
     * 审核人ID
     */
    @TableField("reviewer_id")
    private Long reviewerId;

    /**
     * 审核人姓名
     */
    @TableField("reviewer_name")
    private String reviewerName;

    /**
     * 计划完成时间
     */
    @TableField("plan_complete_date")
    private LocalDate planCompleteDate;
}
