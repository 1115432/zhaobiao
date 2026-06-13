package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告模板视图对象
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@Schema(description = "报告模板视图对象")
public class ReportTemplateVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "报告类型")
    private String reportType;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "状态：0-草稿 1-已发布 2-已归档")
    private Integer status;

    @Schema(description = "输出格式")
    private String outputFormat;

    @Schema(description = "纸张规格")
    private String paperSize;

    @Schema(description = "数据源绑定")
    private String dataSource;

    @Schema(description = "模板描述")
    private String description;

    @Schema(description = "套打模式：0-关闭 1-启用")
    private Integer printMode;

    @Schema(description = "创建人ID")
    private Long createUser;

    @Schema(description = "创建人姓名")
    private String createUserName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
