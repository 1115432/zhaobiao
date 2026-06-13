package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目信息更新DTO
 *
 * @author AI
 * @date 2026-01-27
 */
@Data
@Schema(description = "项目信息更新DTO")
public class ProjectUpdateDto {

    @NotNull(message = "项目ID不能为空")
    @Schema(description = "项目ID")
    private Long id;

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 60, message = "项目名称长度不能超过60个字符")
    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目编号（只读，不可修改）")
    private String projectCode;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "产品分类ID")
    private Long productCategoryId;

    @Schema(description = "项目分类ID")
    private Long projectCategoryId;

    @Size(max = 20, message = "项目类型长度不能超过20个字符")
    @Schema(description = "项目类型（客户类/基础研究类）")
    private String projectType;

    @Size(max = 20, message = "产品组长度不能超过20个字符")
    @Schema(description = "产品组")
    private String productGroup;

    @Size(max = 30, message = "产品型号长度不能超过30个字符")
    @Schema(description = "产品型号")
    private String productModel;

    @Schema(description = "计划开始日期(yyyy-MM格式)")
    private String planStartDate;

    @Schema(description = "计划结束日期(yyyy-MM格式)")
    private String planEndDate;

    @NotBlank(message = "项目状态不能为空")
    @Schema(description = "项目状态(进行中/已完成/终止)")
    private String status;

    @NotNull(message = "项目负责人ID不能为空")
    @Schema(description = "项目负责人ID")
    private Long ownerId;

    @Schema(description = "项目负责人姓名")
    private String ownerName;

    @NotBlank(message = "产品描述不能为空")
    @Size(max = 500, message = "产品描述长度不能超过500个字符")
    @Schema(description = "产品描述")
    private String productDescription;

    @Schema(description = "关联基础研究项目ID")
    private Long relatedResearchProjectId;

    @Schema(description = "关联初始文件UUID")
    private String initialFileId;

    @Schema(description = "关联初始文件名称")
    private String initialFileName;
}
