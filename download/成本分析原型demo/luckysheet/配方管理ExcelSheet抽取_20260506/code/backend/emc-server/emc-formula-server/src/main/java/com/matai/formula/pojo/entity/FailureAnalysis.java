package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 失效分析实体
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_failure_analysis")
@Accessors(chain = true)
@Schema(description = "失效分析实体")
public class FailureAnalysis extends BaseEntity {

    @Schema(description = "案例编号，格式FA-YYYY-XXX")
    @TableField("case_code")
    private String caseCode;

    @Schema(description = "失效类型：abnormal_sample/customer_return/production_abnormal")
    @TableField("failure_type")
    private String failureType;

    @Schema(description = "严重程度：mild/normal/severe")
    @TableField("severity")
    private String severity;

    @Schema(description = "关联配方ID")
    @TableField("formula_id")
    private Long formulaId;

    @Schema(description = "配方版本")
    @TableField("formula_version")
    private String formulaVersion;

    @Schema(description = "关联批次号")
    @TableField("batch_no")
    private String batchNo;

    @Schema(description = "失效现象描述")
    @TableField("failure_description")
    private String failureDescription;

    @Schema(description = "根本原因")
    @TableField("root_cause")
    private String rootCause;

    @Schema(description = "直接原因")
    @TableField("direct_cause")
    private String directCause;

    @Schema(description = "管理原因")
    @TableField("management_cause")
    private String managementCause;

    @Schema(description = "改进建议")
    @TableField("improvement_suggestion")
    private String improvementSuggestion;

    @Schema(description = "分析状态：pending/analyzing/completed/closed")
    @TableField("analysis_status")
    private String analysisStatus;

    @Schema(description = "分析人ID")
    @TableField("analyst_id")
    private Long analystId;

    @Schema(description = "分析报告文件路径")
    @TableField("report_path")
    private String reportPath;
}
