package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告归档视图对象
 */
@Data
@Schema(description = "报告归档视图对象")
public class ReportArchiveVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联报告实例ID")
    private Long reportInstanceId;

    @Schema(description = "报告名称")
    private String reportName;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "输出格式")
    private String outputFormat;

    @Schema(description = "文件存储路径")
    private String filePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "水印标识")
    private String watermark;

    @Schema(description = "归档人姓名")
    private String archiveUserName;

    @Schema(description = "归档时间")
    private LocalDateTime archiveTime;
}
