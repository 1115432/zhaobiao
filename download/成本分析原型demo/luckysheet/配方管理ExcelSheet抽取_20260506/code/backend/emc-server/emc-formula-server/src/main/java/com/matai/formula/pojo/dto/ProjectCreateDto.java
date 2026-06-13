package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目创建数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目创建数据传输对象")
public class ProjectCreateDto {

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称最大长度为200字符")
    @Schema(description = "项目名称")
    private String projectName;

    @Size(max = 100, message = "项目编号最大长度为100字符")
    @Schema(description = "项目编号（后端自动生成，无需传入）")
    private String projectCode;

    @Schema(description = "产品分类ID")
    private Long productCategoryId;

    @Schema(description = "项目分类ID")
    private Long projectCategoryId;

    @NotBlank(message = "项目类型不能为空")
    @Size(max = 20, message = "项目类型最大长度为20字符")
    @Schema(description = "项目类型（客户类/基础研究类）")
    private String projectType;

    @NotBlank(message = "产品组不能为空")
    @Size(max = 20, message = "产品组最大长度为20字符")
    @Schema(description = "产品组（来源于数据字典）")
    private String productGroup;

    @Schema(description = "客户ID（可选）")
    private Long customerId;

    @Size(max = 100, message = "产品型号最大长度为100字符")
    @Schema(description = "产品型号")
    private String productModel;

    @Size(max = 100, message = "物料号最大长度为100字符")
    @Schema(description = "物料号")
    private String materialCode;

    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "计划开始日期格式必须为yyyy-MM")
    @Schema(description = "计划开始日期（格式：yyyy-MM）")
    private String planStartDate;

    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "计划结束日期格式必须为yyyy-MM")
    @Schema(description = "计划结束日期（格式：yyyy-MM）")
    private String planEndDate;

    @Schema(description = "项目负责人ID")
    private Long ownerId;

    @Size(max = 50, message = "项目负责人姓名最大长度为50字符")
    @Schema(description = "项目负责人姓名")
    private String ownerName;

    @Size(max = 500, message = "产品描述最大长度为500字符")
    @Schema(description = "产品描述")
    private String productDescription;

    @Schema(description = "关联基础研究项目ID（客户类项目可选关联）")
    private Long relatedResearchProjectId;

    @Schema(description = "关联初始文件UUID")
    private String initialFileId;

    @Size(max = 200, message = "关联初始文件名称最大长度为200字符")
    @Schema(description = "关联初始文件名称")
    private String initialFileName;
}
