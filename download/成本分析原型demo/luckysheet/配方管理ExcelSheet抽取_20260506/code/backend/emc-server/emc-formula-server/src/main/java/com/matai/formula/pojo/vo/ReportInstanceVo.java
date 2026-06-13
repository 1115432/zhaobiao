package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告实例视图对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告实例视图对象")
public class ReportInstanceVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "报告名称")
    private String reportName;

    @Schema(description = "报告类型")
    private String reportType;

    @Schema(description = "关联模板ID")
    private Long templateId;

    @Schema(description = "使用模板名称")
    private String templateName;

    @Schema(description = "输出格式")
    private String outputFormat;

    @Schema(description = "状态：0-生成中 1-待审核 2-已完成 3-已失败")
    private Integer status;

    @Schema(description = "查询参数")
    private String queryParam;

    @Schema(description = "水印设置")
    private String watermark;

    @Schema(description = "电子签章：0-否 1-是")
    private Integer digitalSign;

    @Schema(description = "文件存储路径")
    private String filePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "失败/驳回原因")
    private String failReason;

    @Schema(description = "生成人姓名")
    private String generateUserName;

    @Schema(description = "生成时间")
    private LocalDateTime generateTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
