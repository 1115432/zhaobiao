package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * APQP项目实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project")
public class Project extends BaseEntity {

    /**
     * 产品分类ID（逻辑关联 apqp_product_category.id）
     */
    @TableField("product_category_id")
    private Long productCategoryId;

    /**
     * 项目分类ID（逻辑关联 apqp_project_category.id）
     */
    @TableField("project_category_id")
    private Long projectCategoryId;

    /**
     * 项目类型（客户类/基础研究类）
     */
    @TableField("project_type")
    private String projectType;

    /**
     * 产品组（来源于数据字典"产品组"配置项）
     */
    @TableField("product_group")
    private String productGroup;

    /**
     * 项目名称
     */
    @TableField("project_name")
    private String projectName;

    /**
     * 项目编号（未删除范围内唯一）
     */
    @TableField("project_code")
    private String projectCode;

    /**
     * 客户ID（逻辑关联 apqp_customer.id）
     */
    @TableField("customer_id")
    private Long customerId;

    /**
     * 产品型号
     */
    @TableField("product_model")
    private String productModel;

    /**
     * 物料号
     */
    @TableField("material_code")
    private String materialCode;

    /**
     * 计划开始日期
     */
    @TableField("plan_start_date")
    private LocalDate planStartDate;

    /**
     * 计划结束日期
     */
    @TableField("plan_end_date")
    private LocalDate planEndDate;

    /**
     * 项目状态
     */
    @TableField("status")
    private String status;

    /**
     * 当前阶段名称
     */
    @TableField("current_stage_name")
    private String currentStageName;

    /**
     * 当前阶段截止日期
     */
    @TableField("current_stage_deadline")
    private LocalDate currentStageDeadline;

    /**
     * 项目负责人ID（逻辑关联 sys_user.id）
     */
    @TableField("owner_id")
    private Long ownerId;

    /**
     * 项目负责人姓名
     */
    @TableField("owner_name")
    private String ownerName;

    /**
     * 产品描述
     */
    @TableField("product_description")
    private String productDescription;

    /**
     * 关联基础研究项目ID（客户类项目可选关联）
     */
    @TableField("related_research_project_id")
    private Long relatedResearchProjectId;

    /**
     * 关联初始文件UUID
     */
    @TableField("initial_file_id")
    private String initialFileId;

    /**
     * 关联初始文件名称
     */
    @TableField("initial_file_name")
    private String initialFileName;

    /**
     * 创建人姓名
     */
    @TableField("creator_name")
    private String creatorName;
}
