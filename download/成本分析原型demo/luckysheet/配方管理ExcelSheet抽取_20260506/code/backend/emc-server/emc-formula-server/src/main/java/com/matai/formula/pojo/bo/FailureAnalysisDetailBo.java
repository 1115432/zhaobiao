package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 失效分析详情业务对象
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "失效分析详情业务对象")
public class FailureAnalysisDetailBo {

    @Schema(description = "案例ID")
    private String id;

    @Schema(description = "案例编号")
    private String caseCode;

    @Schema(description = "失效类型")
    private String failureType;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "配方ID")
    private Long formulaId;

    @Schema(description = "配方名称")
    private String formulaName;

    @Schema(description = "配方版本")
    private String formulaVersion;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "失效现象描述")
    private String failureDescription;

    @Schema(description = "根本原因")
    private String rootCause;

    @Schema(description = "直接原因")
    private String directCause;

    @Schema(description = "管理原因")
    private String managementCause;

    @Schema(description = "改进建议")
    private String improvementSuggestion;

    @Schema(description = "分析状态")
    private String analysisStatus;

    @Schema(description = "分析人ID")
    private Long analystId;

    @Schema(description = "分析人名称")
    private String analystName;

    @Schema(description = "报告文件路径")
    private String reportPath;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "处理时间线")
    private List<TimelineItem> timeline;

    /**
     * 时间线项
     */
    @Data
    @Schema(description = "时间线项")
    public static class TimelineItem {

        @Schema(description = "时间")
        private Date time;

        @Schema(description = "操作描述")
        private String action;

        @Schema(description = "操作人")
        private String operator;
    }
}
