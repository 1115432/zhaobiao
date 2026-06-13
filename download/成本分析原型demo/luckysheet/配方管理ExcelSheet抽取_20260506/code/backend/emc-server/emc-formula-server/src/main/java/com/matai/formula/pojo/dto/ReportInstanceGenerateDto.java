package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告按需生成数据传输对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告按需生成数据传输对象")
public class ReportInstanceGenerateDto {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "模板ID")
    private Long templateId;

    @Size(max = 500, message = "查询参数最大长度为500字符")
    @Schema(description = "查询参数（批次号/配方编号/产品型号）")
    private String queryParam;

    @Schema(description = "时间范围-开始")
    private LocalDateTime timeRangeStart;

    @Schema(description = "时间范围-结束")
    private LocalDateTime timeRangeEnd;

    @NotBlank(message = "输出格式不能为空")
    @Size(max = 20, message = "输出格式最大长度为20字符")
    @Schema(description = "输出格式（PDF/Excel/Word/图片）")
    private String outputFormat;

    @Size(max = 50, message = "水印设置最大长度为50字符")
    @Schema(description = "水印设置（无水印/受控文件/仅供内部参考/草稿）")
    private String watermark;

    @Schema(description = "电子签章：0-否 1-是")
    private Integer digitalSign;

    @Size(max = 200, message = "报告名称最大长度为200字符")
    @Schema(description = "报告名称")
    private String reportName;
}
