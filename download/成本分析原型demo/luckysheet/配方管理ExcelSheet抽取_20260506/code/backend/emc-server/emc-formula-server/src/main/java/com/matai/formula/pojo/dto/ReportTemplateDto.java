package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 报告模板数据传输对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告模板数据传输对象")
public class ReportTemplateDto {

    @NotBlank(message = "模板名称不能为空")
    @Size(max = 200, message = "模板名称最大长度为200字符")
    @Schema(description = "模板名称")
    private String templateName;

    @NotBlank(message = "报告类型不能为空")
    @Size(max = 20, message = "报告类型最大长度为20字符")
    @Schema(description = "报告类型（研发类/生产类/质量类/设备类）")
    private String reportType;

    @Size(max = 20, message = "版本号最大长度为20字符")
    @Schema(description = "版本号")
    private String version;

    @NotBlank(message = "输出格式不能为空")
    @Size(max = 20, message = "输出格式最大长度为20字符")
    @Schema(description = "输出格式（PDF/Excel/Word/图片）")
    private String outputFormat;

    @Size(max = 20, message = "纸张规格最大长度为20字符")
    @Schema(description = "纸张规格（A4/A5/标签纸/自定义）")
    private String paperSize;

    @Size(max = 50, message = "数据源最大长度为50字符")
    @Schema(description = "数据源绑定（配方数据/生产批次/质检数据/设备运行数据）")
    private String dataSource;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "套打模式：0-关闭 1-启用")
    private Integer printMode;
}
