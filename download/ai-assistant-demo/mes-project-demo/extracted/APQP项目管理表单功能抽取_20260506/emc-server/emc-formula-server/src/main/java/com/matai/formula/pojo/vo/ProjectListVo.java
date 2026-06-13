package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "项目列表视图对象")
public class ProjectListVo {

    @Schema(description = "项目ID")
    private Long id;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目编号")
    private String projectCode;

    @Schema(description = "产品分类ID")
    private Long productCategoryId;

    @Schema(description = "产品分类名称")
    private String productCategoryName;

    @Schema(description = "项目类型")
    private String projectType;

    @Schema(description = "产品组")
    private String productGroup;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "产品型号")
    private String productModel;

    @Schema(description = "物料号")
    private String materialCode;

    @Schema(description = "计划开始日期")
    private LocalDate planStartDate;

    @Schema(description = "计划结束日期")
    private LocalDate planEndDate;

    @Schema(description = "项目状态")
    private String status;

    @Schema(description = "当前阶段名称")
    private String currentStageName;

    @Schema(description = "当前阶段截止日期")
    private LocalDate currentStageDeadline;

    @Schema(description = "项目负责人ID")
    private Long ownerId;

    @Schema(description = "项目负责人姓名")
    private String ownerName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人姓名")
    private String creatorName;
}
